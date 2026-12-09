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
import com.kevin.firetvmanager.databinding.FragmentConnectionBinding
import kotlinx.coroutines.launch

class ConnectionFragment : Fragment() {

    private var _binding: FragmentConnectionBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: Prefs

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConnectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = Prefs(requireContext())

        binding.editIp.setText(prefs.ip)
        binding.editPort.setText(prefs.port.toString())
        updateStatus()

        binding.btnConnect.setOnClickListener {
            val ip = binding.editIp.text?.toString()?.trim().orEmpty()
            val port = binding.editPort.text?.toString()?.trim()?.toIntOrNull() ?: 5555
            if (ip.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.toast_enter_ip), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.ip = ip
            prefs.port = port
            setBusy(true)
            viewLifecycleOwner.lifecycleScope.launch {
                val result = AdbManager.connect(requireContext(), ip, port)
                setBusy(false)
                result.onSuccess {
                    Toast.makeText(requireContext(), getString(R.string.toast_connected, ip, port), Toast.LENGTH_SHORT).show()
                    AdbManager.checkScriptStatus()
                }.onFailure { e ->
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.toast_connect_failed, e.message.orEmpty()),
                        Toast.LENGTH_LONG
                    ).show()
                }
                updateStatus()
            }
        }

        binding.btnDisconnect.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                AdbManager.disconnect()
                updateStatus()
            }
        }

        binding.btnInstallScript.setOnClickListener {
            setBusy(true)
            viewLifecycleOwner.lifecycleScope.launch {
                runCatching {
                    val context = requireContext()

                    val checkRes = AdbManager.shell("[ -f /sdcard/firetv-remapper.sh ] && echo 'exists'")
                    if (checkRes.getOrNull()?.contains("exists") == true) {
                        return@runCatching "ALREADY_EXISTS"
                    }

                    val p = Prefs(context)
                    val localScript = ScriptStore.readLocal(context)
                    val updatedScript = ScriptStore.applyPackages(localScript, p)
                    ScriptStore.writeLocal(context, updatedScript)

                    val localFile = ScriptStore.localFile(context)
                    val pushRes = AdbManager.push(localFile, "/sdcard/firetv-remapper.sh")
                    check(pushRes.isSuccess) { pushRes.exceptionOrNull()?.message ?: getString(R.string.err_push_file) }

                    val startRes = AdbManager.shell("pkill -9 -f firetv-remapper.sh; pkill -9 -f getevent; cd /sdcard && nohup sh /sdcard/firetv-remapper.sh >/dev/null 2>&1 & sleep 1; sh /sdcard/firetv-remapper.sh status")
                    check(startRes.isSuccess) { startRes.exceptionOrNull()?.message ?: getString(R.string.err_start_script) }

                    startRes.getOrThrow()
                }.onSuccess { output ->
                    setBusy(false)
                    if (output == "ALREADY_EXISTS") {
                        Toast.makeText(
                            requireContext(),
                            getString(R.string.toast_script_already_exists),
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        AdbManager.setScriptRunningState(true)
                        Toast.makeText(
                            requireContext(),
                            getString(R.string.toast_script_installed, output),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }.onFailure { e ->
                    setBusy(false)
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.toast_script_install_failed, e.message.orEmpty()),
                        Toast.LENGTH_LONG
                    ).show()
                }
                updateStatus()
            }
        }
    }

    private fun setBusy(busy: Boolean) {
        binding.progress.visibility = if (busy) View.VISIBLE else View.GONE
        binding.btnConnect.isEnabled = !busy
        binding.btnInstallScript.isEnabled = !busy && AdbManager.isConnected
        binding.btnDisconnect.isEnabled = !busy && AdbManager.isConnected
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
        if (AdbManager.isConnected) {
            viewLifecycleOwner.lifecycleScope.launch {
                AdbManager.checkScriptStatus()
            }
        }
    }

    private fun updateStatus() {
        val connected = AdbManager.isConnected
        binding.textStatus.text = if (connected) {
            getString(R.string.status_connected, AdbManager.currentTarget.orEmpty())
        } else {
            getString(R.string.status_disconnected)
        }
        binding.btnInstallScript.visibility = if (connected) View.VISIBLE else View.GONE
        binding.btnDisconnect.isEnabled = connected
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
