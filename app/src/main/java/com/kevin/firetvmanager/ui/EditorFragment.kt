package com.kevin.firetvmanager.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.kevin.firetvmanager.AdbManager
import com.kevin.firetvmanager.Prefs
import com.kevin.firetvmanager.R
import com.kevin.firetvmanager.ScriptStore
import com.kevin.firetvmanager.databinding.FragmentEditorBinding
import kotlinx.coroutines.launch

class EditorFragment : Fragment() {

    private var _binding: FragmentEditorBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: Prefs

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = Prefs(requireContext())
        binding.editScript.setText(ScriptStore.readLocal(requireContext()))

        binding.btnLoadDefault.setOnClickListener {
            val defaultScript = ScriptStore.readDefault(requireContext())
            binding.editScript.setText(defaultScript)
            ScriptStore.writeLocal(requireContext(), defaultScript)
            prefs.syncFromScript(defaultScript)
            Toast.makeText(requireContext(), getString(R.string.toast_default_loaded), Toast.LENGTH_SHORT).show()
        }

        binding.btnApplyPackages.setOnClickListener {
            val current = binding.editScript.text?.toString().orEmpty()
            val updated = ScriptStore.applyPackages(current, prefs)
            binding.editScript.setText(updated)
            ScriptStore.writeLocal(requireContext(), updated)
            Toast.makeText(requireContext(), getString(R.string.toast_packages_applied), Toast.LENGTH_SHORT).show()
        }

        binding.btnSaveLocal.setOnClickListener {
            saveLocal()
            Toast.makeText(requireContext(), getString(R.string.toast_saved_local), Toast.LENGTH_SHORT).show()
        }

        binding.btnPush.setOnClickListener {
            saveLocal()
            val remotePath = binding.editRemotePath.text?.toString()?.trim()
                ?.ifEmpty { "/sdcard/firetv-remapper.sh" } ?: "/sdcard/firetv-remapper.sh"
            setBusy(true)
            viewLifecycleOwner.lifecycleScope.launch {
                val result = AdbManager.push(ScriptStore.localFile(requireContext()), remotePath)
                setBusy(false)
                result.onSuccess {
                    Toast.makeText(requireContext(), getString(R.string.toast_pushed, remotePath), Toast.LENGTH_SHORT).show()
                }.onFailure { e ->
                    Toast.makeText(requireContext(), getString(R.string.toast_push_failed, e.message.orEmpty()), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            val local = ScriptStore.readLocal(requireContext())
            if (binding.editScript.text?.toString() != local) {
                binding.editScript.setText(local)
            }
        }
    }

    private fun saveLocal() {
        val content = binding.editScript.text?.toString().orEmpty()
        ScriptStore.writeLocal(requireContext(), content)
        prefs.syncFromScript(content)
    }

    private fun setBusy(busy: Boolean) {
        binding.btnPush.isEnabled = !busy
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
