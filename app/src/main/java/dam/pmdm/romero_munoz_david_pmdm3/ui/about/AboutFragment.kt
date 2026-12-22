package dam.pmdm.romero_munoz_david_pmdm3.ui.about

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import dam.pmdm.romero_munoz_david_pmdm3.BuildConfig
import dam.pmdm.romero_munoz_david_pmdm3.R
import dam.pmdm.romero_munoz_david_pmdm3.databinding.FragmentAboutBinding

class AboutFragment : Fragment(R.layout.fragment_about) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentAboutBinding.bind(view)

        binding.versionText.text = "Versión ${BuildConfig.VERSION_NAME}"
        binding.closeButton.setOnClickListener { findNavController().popBackStack() }
    }
}