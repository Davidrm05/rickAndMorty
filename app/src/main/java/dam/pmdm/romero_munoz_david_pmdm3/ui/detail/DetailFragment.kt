package dam.pmdm.romero_munoz_david_pmdm3.ui.detail

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import dam.pmdm.romero_munoz_david_pmdm3.R
import dam.pmdm.romero_munoz_david_pmdm3.data.ApiClient
import dam.pmdm.romero_munoz_david_pmdm3.data.SeriesCharacter
import dam.pmdm.romero_munoz_david_pmdm3.databinding.FragmentDetailBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DetailFragment : Fragment(R.layout.fragment_detail) {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private val adapter = CharacterAdapter()
    private var registration: ListenerRegistration? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDetailBinding.bind(view)

        val args = requireArguments()
        val code = args.getString("code").orEmpty()
        binding.nameText.text = args.getString("name")
        binding.infoText.text = "$code · ${args.getString("date")}"

        binding.charactersRecycler.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.charactersRecycler.adapter = adapter

        setupSeenSwitch(args.getInt("id"), code)

        // De cada URL nos quedamos con el número final: .../character/1
        val ids = args.getStringArrayList("characters").orEmpty()
            .map { it.substringAfterLast("/") }
        loadCharacters(ids)
    }

    private fun setupSeenSwitch(episodeId: Int, code: String) {
        val document = FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(FirebaseAuth.getInstance().currentUser!!.uid)
            .collection("vistos")
            .document(episodeId.toString())

        binding.seenSwitch.isEnabled = false
        registration = document.addSnapshotListener { snapshot, exception ->
            if (exception != null || snapshot == null) return@addSnapshotListener
            _binding?.seenSwitch?.isChecked = snapshot.exists()
            _binding?.seenSwitch?.isEnabled = true
        }

        binding.seenSwitch.setOnClickListener {
            val task = if (binding.seenSwitch.isChecked) {
                document.set(
                    mapOf("codigo" to code)
                )
            } else {
                document.delete()
            }
            task.addOnFailureListener {
                Toast.makeText(context, "No se pudo guardar: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun loadCharacters(ids: List<String>) {
        when (ids.size) {
            0 -> showCharacters(emptyList())
            1 -> ApiClient.service.getCharacter(ids[0]).enqueue(callback { listOf(it) })
            else -> ApiClient.service.getCharacters(ids.joinToString(",")).enqueue(callback { it })
        }
    }

    private fun <T> callback(toList: (T) -> List<SeriesCharacter>) = object : Callback<T> {
        override fun onResponse(call: Call<T>, response: Response<T>) {
            val body = response.body()
            if (response.isSuccessful && body != null) {
                showCharacters(toList(body))
            } else {
                _binding?.messageText?.text = "Error ${response.code()}"
            }
        }

        override fun onFailure(call: Call<T>, t: Throwable) {
            _binding?.messageText?.text = "No se pudieron cargar los personajes"
        }
    }

    private fun showCharacters(characters: List<SeriesCharacter>) {
        val binding = _binding ?: return
        adapter.update(characters)
        binding.messageText.visibility = if (characters.isEmpty()) View.VISIBLE else View.GONE
        binding.messageText.text = "Sin personajes"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        registration?.remove()
        _binding = null
    }
}