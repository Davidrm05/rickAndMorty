package dam.pmdm.romero_munoz_david_pmdm3.ui.episodes

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import dam.pmdm.romero_munoz_david_pmdm3.R
import dam.pmdm.romero_munoz_david_pmdm3.data.ApiClient
import dam.pmdm.romero_munoz_david_pmdm3.data.Episode
import dam.pmdm.romero_munoz_david_pmdm3.data.EpisodeResponse
import dam.pmdm.romero_munoz_david_pmdm3.databinding.FragmentEpisodesBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EpisodesFragment : Fragment(R.layout.fragment_episodes) {

    private var _binding: FragmentEpisodesBinding? = null
    private val binding get() = _binding!!

    private val adapter = EpisodeAdapter(
        onClick = { episode ->
            if (isSelectionMode) {
                toggleSelection(episode)
            } else {
                openEpisode(episode)
            }
        },
        onLongClick = { episode ->
            toggleSelection(episode)
        }
    )

    private var episodes = listOf<Episode>()
    private var seenIds = setOf<Int>()
    private var loading = false
    private var error: String? = null
    private var call: Call<EpisodeResponse>? = null
    private var registration: ListenerRegistration? = null

    private val selectedIds = mutableSetOf<Int>()

    private val isSelectionMode: Boolean
        get() = selectedIds.isNotEmpty()

    private var onlySeen = false

    // usuarios/{uid}/vistos
    private val seenCollection
        get() = FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(FirebaseAuth.getInstance().currentUser!!.uid)
            .collection("vistos")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentEpisodesBinding.bind(view)

        binding.episodesRecycler.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.episodesRecycler.adapter = adapter
        binding.filterGroup.check(if (onlySeen) R.id.seenButton else R.id.allButton)
        binding.filterGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                onlySeen = checkedId == R.id.seenButton
                showEpisodes()
            }
        }

        listenSeenEpisodes()
        if (episodes.isEmpty()) loadEpisodes() else showEpisodes()

        binding.markSeenButton.setOnClickListener {
            markSelectedAsSeen()
        }

        binding.cancelSelectionButton.setOnClickListener {
            clearSelection()
        }
    }

    private fun listenSeenEpisodes() {
        registration = seenCollection.addSnapshotListener { snapshot, exception ->
            if (exception != null) {
                Toast.makeText(context, "Error de Firestore: ${exception.localizedMessage}", Toast.LENGTH_LONG).show()
                return@addSnapshotListener
            }
            seenIds = snapshot?.documents?.mapNotNull { it.id.toIntOrNull() }?.toSet().orEmpty()
            showEpisodes()
        }
    }

    private fun loadEpisodes() {
        loading = true
        error = null
        showEpisodes()
        loadPage(1, mutableListOf())
    }

    private fun loadPage(page: Int, loaded: MutableList<Episode>) {
        call = ApiClient.service.getEpisodes(page)
        call?.enqueue(object : Callback<EpisodeResponse> {
            override fun onResponse(call: Call<EpisodeResponse>, response: Response<EpisodeResponse>) {
                val body = response.body()
                if (!response.isSuccessful || body == null) {
                    showError("Error ${response.code()}")
                    return
                }
                loaded.addAll(body.results)
                if (page < body.info.pages) {
                    loadPage(page + 1, loaded)
                } else {
                    episodes = loaded
                    loading = false
                    showEpisodes()
                }
            }

            override fun onFailure(call: Call<EpisodeResponse>, t: Throwable) {
                if (!call.isCanceled) showError("Sin conexión")
            }
        })
    }

    private fun showError(message: String) {
        loading = false
        error = "$message. Toca aquí para reintentar."
        showEpisodes()
    }

    private fun showEpisodes() {
        val binding = _binding ?: return

        val visible = if (onlySeen) {
            episodes.filter { it.id in seenIds }
        } else {
            episodes
        }

        adapter.update(
            visible,
            seenIds,
            selectedIds
        )

        binding.selectionActions.visibility =
            if (isSelectionMode) View.VISIBLE else View.GONE

        binding.selectionCount.text =
            "${selectedIds.size} seleccionados"
    }

    private fun openEpisode(episode: Episode) {
        findNavController().navigate(
            R.id.action_episodes_to_detail,
            bundleOf(
                "id" to episode.id,
                "name" to episode.name,
                "code" to episode.code,
                "date" to episode.airDate,
                "characters" to ArrayList(episode.characters)
            )
        )
    }

    private fun toggleSelection(episode: Episode) {
        if (episode.id in selectedIds) {
            selectedIds.remove(episode.id)
        } else if (episode.id !in seenIds) {
            selectedIds.add(episode.id)
        }

        showEpisodes()
    }

    private fun clearSelection() {
        selectedIds.clear()
        showEpisodes()
    }

    private fun markSelectedAsSeen() {
        val ids = selectedIds.toList()
        if (ids.isEmpty()) return
        val batch = FirebaseFirestore.getInstance().batch()

        ids.forEach { id ->
            val episode = episodes.find { it.id == id } ?: return@forEach
            val document = seenCollection.document(id.toString())
            batch.set(
                document,
                mapOf("codigo" to episode.code)
            )
        }

        batch.commit()
            .addOnSuccessListener {
                selectedIds.clear()
                showEpisodes()
                Toast.makeText(
                    context,
                    "Episodios marcados como vistos"
                    ,
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(
                    context,
                    "No se pudo guardar: ${exception.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        call?.cancel()
        loading = false
        registration?.remove()
        _binding = null
    }
}