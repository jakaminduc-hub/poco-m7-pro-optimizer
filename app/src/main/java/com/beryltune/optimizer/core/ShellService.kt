package com.beryltune.optimizer.core

import com.beryltune.optimizer.IShellService
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/**
 * Executed inside Shizuku's privileged shell process (uid 2000).
 * Both stdout and stderr are drained on dedicated threads to prevent buffer deadlocks.
 */
class ShellService : IShellService.Stub() {

    override fun exec(command: String, timeoutMillis: Long): String {
        val safeTimeout = timeoutMillis.coerceIn(1_000L, 120_000L)
        var process: Process? = null
        return try {
            process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(false)
                .start()

            val stdoutBuf = StringBuilder()
            val stderrBuf = StringBuilder()

            val stdoutThread = Thread {
                try {
                    BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                        var line = reader.readLine()
                        while (line != null) {
                            if (stdoutBuf.length < MAX_OUTPUT_CHARS) {
                                stdoutBuf.appendLine(line)
                            }
                            line = reader.readLine()
                        }
                    }
                } catch (_: Throwable) {
                }
            }.apply { isDaemon = true; start() }

            val stderrThread = Thread {
                try {
                    BufferedReader(InputStreamReader(process.errorStream)).use { reader ->
                        var line = reader.readLine()
                        while (line != null) {
                            if (stderrBuf.length < MAX_OUTPUT_CHARS) {
                                stderrBuf.appendLine(line)
                            }
                            line = reader.readLine()
                        }
                    }
                } catch (_: Throwable) {
                }
            }.apply { isDaemon = true; start() }

            val finished = process.waitFor(safeTimeout, TimeUnit.MILLISECONDS)
            if (!finished) {
                process.destroyForcibly()
                return formatResult(
                    exitCode = -1,
                    stdout = stdoutBuf.toString().trim(),
                    stderr = "Timeout sau ${safeTimeout / 1000}s"
                )
            }

            stdoutThread.join(1_500L)
            stderrThread.join(1_500L)

            formatResult(
                exitCode = process.exitValue(),
                stdout = stdoutBuf.toString().trim(),
                stderr = stderrBuf.toString().trim()
            )
        } catch (t: Throwable) {
            process?.destroyForcibly()
            formatResult(exitCode = -2, stdout = "", stderr = t.message ?: t.javaClass.simpleName)
        }
    }

    override fun destroy() {
        exitProcess(0)
    }

    private fun formatResult(exitCode: Int, stdout: String, stderr: String): String {
        return buildString {
            append("EXIT:").append(exitCode).append('\n')
            append("STDOUT:\n").append(stdout).append('\n')
            append("STDERR:\n").append(stderr)
        }
    }

    companion object {
        private const val MAX_OUTPUT_CHARS = 32_000
    }
}
