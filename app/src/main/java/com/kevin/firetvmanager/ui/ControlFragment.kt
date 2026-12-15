package com.kevin.firetvmanager.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.kevin.firetvmanager.AdbManager
import com.kevin.firetvmanager.databinding.FragmentControlBinding
import kotlinx.coroutines.launch

class ControlFragment : Fragment() {

    private var _binding: FragmentControlBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentControlBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateControls()

        binding.btnStop.setOnClickListener {
            val path = binding.editScriptPath.text?.toString()?.trim()
                ?.ifEmpty { "/sdcard/firetv-remapper.sh" } ?: "/sdcard/firetv-remapper.sh"
            val cmd = "sh \"$path\" stop"
            runCommandWithLog("=== PARANDO SCRIPT ===", cmd) {
                viewLifecycleOwner.lifecycleScope.launch {
                    AdbManager.checkScriptStatus()
                }
            }
        }

        binding.btnStart.setOnClickListener {
            val path = binding.editScriptPath.text?.toString()?.trim()
                ?.ifEmpty { "/sdcard/firetv-remapper.sh" } ?: "/sdcard/firetv-remapper.sh"
            val cmd = "sh \"$path\""
            runCommandWithLog("=== INICIANDO SCRIPT ===", cmd) {
                viewLifecycleOwner.lifecycleScope.launch {
                    AdbManager.checkScriptStatus()
                }
            }
        }

        binding.btnStatus.setOnClickListener {
            val path = binding.editScriptPath.text?.toString()?.trim()
                ?.ifEmpty { "/sdcard/firetv-remapper.sh" } ?: "/sdcard/firetv-remapper.sh"
            val cmd = "sh \"$path\" status && true"
            runCommandWithLog("=== VERIFICANDO STATUS ===", cmd) {
                viewLifecycleOwner.lifecycleScope.launch {
                    AdbManager.checkScriptStatus()
                }
            }
        }

        binding.btnLog.setOnClickListener {
            val logPath = binding.editLogPath.text?.toString()?.trim()
                ?.ifEmpty { "/sdcard/firetv-remapper.log" } ?: "/sdcard/firetv-remapper.log"
            val cmd = "tail -n 100 \"$logPath\" && true"
            runCommandWithLog("=== ÚLTIMOS LOGS ===", cmd)
        }
    }

    private fun runCommandWithLog(header: String, command: String, onFinished: (() -> Unit)? = null) {
        setBusy(true)
        viewLifecycleOwner.lifecycleScope.launch {
            val result = AdbManager.shell(command)
            setBusy(false)
            val output = result.getOrElse { "Erro: ${it.message}" }
            binding.textOutput.text = "$header\n\n[Comando executado]:\n$command\n\n[Resultado / Logs]:\n$output"
            onFinished?.invoke()
        }
    }

    private fun updateControls() {
        val connected = AdbManager.isConnected
        binding.btnStart.isEnabled = connected
        binding.btnStop.isEnabled = connected
        binding.btnStatus.isEnabled = connected
        binding.btnLog.isEnabled = connected
    }

    private fun setBusy(busy: Boolean) {
        binding.progress.visibility = if (busy) View.VISIBLE else View.GONE
        val connected = AdbManager.isConnected
        binding.btnStart.isEnabled = !busy && connected
        binding.btnStop.isEnabled = !busy && connected
        binding.btnStatus.isEnabled = !busy && connected
        binding.btnLog.isEnabled = !busy && connected
    }

    override fun onResume() {
        super.onResume()
        updateControls()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
