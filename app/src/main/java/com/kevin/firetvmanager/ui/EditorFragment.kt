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
            binding.editScript.setText(ScriptStore.readDefault(requireContext()))
            Toast.makeText(requireContext(), "Versão padrão carregada (ainda não salva).", Toast.LENGTH_SHORT).show()
        }

        binding.btnApplyPackages.setOnClickListener {
            val current = binding.editScript.text?.toString().orEmpty()
            val updated = ScriptStore.applyPackages(current, prefs)
            binding.editScript.setText(updated)
            Toast.makeText(requireContext(), "Nomes de pacote aplicados ao código.", Toast.LENGTH_SHORT).show()
        }

        binding.btnSaveLocal.setOnClickListener {
            saveLocal()
            Toast.makeText(requireContext(), "Salvo neste aparelho.", Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(requireContext(), "Script enviado para $remotePath.", Toast.LENGTH_SHORT).show()
                }.onFailure { e ->
                    Toast.makeText(requireContext(), "Falha ao enviar: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun saveLocal() {
        ScriptStore.writeLocal(requireContext(), binding.editScript.text?.toString().orEmpty())
    }

    private fun setBusy(busy: Boolean) {
        binding.btnPush.isEnabled = !busy
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
