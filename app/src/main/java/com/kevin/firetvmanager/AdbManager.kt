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
            val response = dadb?.shell(
                "P=\$(cat /sdcard/firetv-remapper.supervisor.pid 2>/dev/null); " +
                    "case \"\$P\" in ''|*[!0-9]*) exit 0;; esac; " +
                    "kill -0 \"\$P\" 2>/dev/null || exit 0; " +
                    "S=\$(cat /proc/\$P/stat 2>/dev/null); S=\${S##*) }; " +
                    "case \"\$S\" in Z*) exit 0;; esac; " +
                    "C=\$(tr '\\000' ' ' < /proc/\$P/cmdline 2>/dev/null); " +
                    "case \"\$C\" in *firetv-remapper.sh\\ supervise*) ;; *) exit 0;; esac; " +
                    "H=\$(cat /sdcard/firetv-remapper.heartbeat 2>/dev/null); " +
                    "case \"\$H\" in ''|*[!0-9]*) exit 0;; esac; " +
                    "N=\$(date +%s); [ \$((N-H)) -le 60 ] && echo __REMAPPER_RUNNING__"
            )
            response?.exitCode == 0 && response.output.contains("__REMAPPER_RUNNING__")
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
