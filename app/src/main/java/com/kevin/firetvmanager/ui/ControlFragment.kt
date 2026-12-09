package com.kevin.firetvmanager.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.kevin.firetvmanager.AdbManager
import com.kevin.firetvmanager.R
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
            setBusy(true)
            viewLifecycleOwner.lifecycleScope.launch {
                AdbManager.shell("pkill -9 -f firetv-remapper.sh; pkill -9 -f getevent")
                AdbManager.setScriptRunningState(false)
                setBusy(false)
                binding.textOutput.text = getString(R.string.msg_stopped)
            }
        }

        binding.btnStart.setOnClickListener {
            val path = binding.editScriptPath.text?.toString()?.trim()
                ?.ifEmpty { "/sdcard/firetv-remapper.sh" } ?: "/sdcard/firetv-remapper.sh"
            setBusy(true)
            viewLifecycleOwner.lifecycleScope.launch {
                AdbManager.shell("pkill -9 -f firetv-remapper.sh; pkill -9 -f getevent; cd /sdcard && nohup sh \"$path\" >/dev/null 2>&1 & sleep 1")
                AdbManager.setScriptRunningState(true)
                setBusy(false)
                binding.textOutput.text = getString(R.string.msg_started)
            }
        }

        binding.btnStatus.setOnClickListener {
            val path = binding.editScriptPath.text?.toString()?.trim()
                ?.ifEmpty { "/sdcard/firetv-remapper.sh" } ?: "/sdcard/firetv-remapper.sh"
            run("sh \"$path\" status")
            viewLifecycleOwner.lifecycleScope.launch {
                AdbManager.checkScriptStatus()
            }
        }

        binding.btnLog.setOnClickListener {
            val logPath = binding.editLogPath.text?.toString()?.trim()
                ?.ifEmpty { "/sdcard/firetv-remapper.log" } ?: "/sdcard/firetv-remapper.log"
            run("tail -n 100 \"$logPath\"")
        }
    }

    private fun run(command: String) {
        setBusy(true)
        viewLifecycleOwner.lifecycleScope.launch {
            val result = AdbManager.shell(command)
            setBusy(false)
            val errPrefix = getString(R.string.err_prefix, "")
            binding.textOutput.text = result.getOrElse { "$errPrefix ${it.message}" }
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
