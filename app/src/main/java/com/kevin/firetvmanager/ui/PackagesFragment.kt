package com.kevin.firetvmanager.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.kevin.firetvmanager.Prefs
import com.kevin.firetvmanager.R
import com.kevin.firetvmanager.ScriptStore
import com.kevin.firetvmanager.databinding.FragmentPackagesBinding

class PackagesFragment : Fragment() {

    private var _binding: FragmentPackagesBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: Prefs

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPackagesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = Prefs(requireContext())
        loadFields()

        binding.btnSavePackages.setOnClickListener {
            prefs.app1Package = binding.editApp1.text?.toString()?.trim().orEmpty()
            prefs.app1Code = binding.editApp1Code.text?.toString()?.trim().orEmpty().ifEmpty { "02e9" }
            prefs.app2Package = binding.editApp2.text?.toString()?.trim().orEmpty()
            prefs.app2Code = binding.editApp2Code.text?.toString()?.trim().orEmpty().ifEmpty { "02e8" }
            prefs.app3Package = binding.editApp3.text?.toString()?.trim().orEmpty()
            prefs.app3Code = binding.editApp3Code.text?.toString()?.trim().orEmpty().ifEmpty { "02ea" }
            prefs.app4Package = binding.editApp4.text?.toString()?.trim().orEmpty()
            prefs.app4Code = binding.editApp4Code.text?.toString()?.trim().orEmpty().ifEmpty { "02eb" }
            prefs.liveTvPackage = binding.editLiveTvPackage.text?.toString()?.trim().orEmpty()
            prefs.liveTvTarget = binding.editLiveTvTarget.text?.toString()?.trim().orEmpty()

            val currentScript = ScriptStore.readLocal(requireContext())
            val updatedScript = ScriptStore.applyPackages(currentScript, prefs)
            ScriptStore.writeLocal(requireContext(), updatedScript)

            Toast.makeText(requireContext(), getString(R.string.toast_packages_saved), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            loadFields()
        }
    }

    private fun loadFields() {
        binding.editApp1.setText(prefs.app1Package)
        binding.editApp1Code.setText(prefs.app1Code)
        binding.editApp2.setText(prefs.app2Package)
        binding.editApp2Code.setText(prefs.app2Code)
        binding.editApp3.setText(prefs.app3Package)
        binding.editApp3Code.setText(prefs.app3Code)
        binding.editApp4.setText(prefs.app4Package)
        binding.editApp4Code.setText(prefs.app4Code)
        binding.editLiveTvPackage.setText(prefs.liveTvPackage)
        binding.editLiveTvTarget.setText(prefs.liveTvTarget)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
