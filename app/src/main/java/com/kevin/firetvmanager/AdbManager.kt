package com.kevin.firetvmanager

import android.content.Context
import dadb.AdbKeyPair
import dadb.Dadb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Thin wrapper around the dadb library.
 * All network and IO operations run on Dispatchers.IO.
 */
object AdbManager {

    @Volatile
    private var dadb: Dadb? = null

    @Volatile
    private var lastIp: String? = null

    @Volatile
    private var lastPort: Int = 0

    @Volatile
    var isScriptRunning: Boolean = false
        private set

    var onStatusChanged: ((Boolean) -> Unit)? = null

    val isConnected: Boolean
        get() = dadb != null

    val currentTarget: String?
        get() = lastIp?.let { "$it:$lastPort" }

    fun setScriptRunningState(running: Boolean) {
        isScriptRunning = running
        onStatusChanged?.invoke(running)
    }

    suspend fun checkScriptStatus(): Boolean = withContext(Dispatchers.IO) {
        if (!isConnected) {
            setScriptRunningState(false)
            return@withContext false
        }
        val running = runCatching {
            val pgrepRes = dadb?.shell("pgrep -f firetv-remapper.sh")
            if (pgrepRes != null && pgrepRes.exitCode == 0 && pgrepRes.output.trim().isNotEmpty()) {
                true
            } else {
                val statusRes = dadb?.shell("sh /sdcard/firetv-remapper.sh status")
                if (statusRes != null && statusRes.exitCode == 0) {
                    val out = statusRes.output
                    out.contains("RUNNING", ignoreCase = true) ||
                    out.contains("WORKER", ignoreCase = true) ||
                    (out.contains("supervisor=") && !out.contains("supervisor=\n") && !out.endsWith("supervisor="))
                } else {
                    false
                }
            }
        }.getOrDefault(false)

        setScriptRunningState(running)
        running
    }

    /**
     * Reads the persisted ADB key pair.
     * Generates the keys on first use.
     */
    private fun keyPair(context: Context): AdbKeyPair {
        val dir = context.applicationContext.filesDir

        val privateKeyFile = File(dir, "adbkey")
        val publicKeyFile = File(dir, "adbkey.pub")

        if (!privateKeyFile.exists() || !publicKeyFile.exists()) {
            AdbKeyPair.generate(privateKeyFile, publicKeyFile)
        }

        return AdbKeyPair.read(privateKeyFile, publicKeyFile)
    }

    suspend fun connect(
        context: Context,
        ip: String,
        port: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {

        runCatching {
            require(ip.isNotBlank()) {
                "Informe o endereço IP da Fire TV."
            }

            require(port in 1..65535) {
                "Porta ADB inválida."
            }

            disconnectBlocking()

            val connection = Dadb.create(
                ip,
                port,
                keyPair(context.applicationContext)
            )

            try {
                val response = connection.shell("echo ok")

                check(response.exitCode == 0) {
                    "Falha ao validar conexão ADB: ${response.allOutput}"
                }

                dadb = connection
                lastIp = ip
                lastPort = port

            } catch (e: Exception) {
                try {
                    connection.close()
                } catch (_: Exception) {
                    // Ignore cleanup errors.
                }

                throw e
            }
        }
    }

    suspend fun disconnect() = withContext(Dispatchers.IO) {
        disconnectBlocking()
    }

    private fun disconnectBlocking() {
        try {
            dadb?.close()
        } catch (_: Exception) {
            // Ignore cleanup errors.
        } finally {
            dadb = null
            lastIp = null
            lastPort = 0
            setScriptRunningState(false)
        }
    }

    /**
     * Runs a shell command and returns combined output.
     */
    suspend fun shell(command: String): Result<String> =
        withContext(Dispatchers.IO) {

            runCatching {
                val connection = dadb
                    ?: error("Não conectado. Abra a aba Conexão primeiro.")

                val response = connection.shell(command)

                val output = buildString {
                    if (response.output.isNotEmpty()) {
                        append(response.output)
                    }

                    if (response.errorOutput.isNotEmpty()) {
                        append("\n")
                        append(response.errorOutput)
                    }

                    if (response.exitCode != 0) {
                        append("\n[exit code ${response.exitCode}]")
                    }
                }.trim()

                output
            }
        }

    /**
     * Pushes a local file to an absolute path on the Fire TV.
     */
    suspend fun push(
        localFile: File,
        remotePath: String
    ): Result<Unit> = withContext(Dispatchers.IO) {

        runCatching {
            val connection = dadb
                ?: error("Não conectado. Abra a aba Conexão primeiro.")

            require(localFile.exists() && localFile.isFile) {
                "Arquivo local não encontrado: ${localFile.absolutePath}"
            }

            val result = connection.push(localFile, remotePath)

            check(result !is dadb.SyncResult.Failure) {
                "Falha ao enviar arquivo para a Fire TV: $result"
            }

            Unit
        }
    }
}
