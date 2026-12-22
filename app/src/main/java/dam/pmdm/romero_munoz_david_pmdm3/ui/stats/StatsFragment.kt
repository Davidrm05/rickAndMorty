package dam.pmdm.romero_munoz_david_pmdm3.ui.stats

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import dam.pmdm.romero_munoz_david_pmdm3.R
import dam.pmdm.romero_munoz_david_pmdm3.data.ApiClient
import dam.pmdm.romero_munoz_david_pmdm3.data.EpisodeResponse
import dam.pmdm.romero_munoz_david_pmdm3.databinding.FragmentStatsBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlin.math.roundToInt

class StatsFragment : Fragment(R.layout.fragment_stats) {

    private var _binding: FragmentStatsBinding? = null
    private var registration: ListenerRegistration? = null
    private var seen: Int? = null
    private var total: Int? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStatsBinding.bind(view)

        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        registration = FirebaseFirestore.getInstance()
            .collection("usuarios").document(uid).collection("vistos")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null || snapshot == null) {
                    _binding?.countText?.text = "No se pudieron cargar los vistos"
                    return@addSnapshotListener
                }
                seen = snapshot.size()
                showStats()
            }

        loadTotal()
    }

    private fun loadTotal() {
        ApiClient.service.getEpisodes(1).enqueue(object : Callback<EpisodeResponse> {
            override fun onResponse(call: Call<EpisodeResponse>, response: Response<EpisodeResponse>) {
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    total = body.info.count
                    showStats()
                } else {
                    _binding?.countText?.text = "Error ${response.code()}"
                }
            }

            override fun onFailure(call: Call<EpisodeResponse>, t: Throwable) {
                _binding?.countText?.text = "Sin conexión"
            }
        })
    }

    // Solo pinta cuando ya han llegado los dos datos
    private fun showStats() {
        val binding = _binding ?: return
        val seenCount = seen ?: return
        val totalCount = total ?: return
        if (totalCount == 0) return

        val fraction = seenCount.toFloat() / totalCount
        binding.countText.text = "Has visto $seenCount de $totalCount episodios"
        binding.percentText.text = "${(fraction * 100).roundToInt()} % completado"
        binding.pieChart.fraction = fraction
    }

    override fun onDestroyView() {
        super.onDestroyView()
        registration?.remove()
        _binding = null
    }
}