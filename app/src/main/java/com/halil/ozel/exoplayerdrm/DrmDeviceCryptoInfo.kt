package com.halil.ozel.exoplayerdrm

import android.media.MediaDrm
import android.media.UnsupportedSchemeException
import androidx.media3.common.C
import java.util.UUID

/**
 * Reads the Widevine and ClearKey properties of this device. A vendor may leave some of them out,
 * and those are shown as `n/a`.
 */
object DrmDeviceCryptoInfo {

    private val QUERY_PROPERTIES = listOf(
        "securityLevel",
        "hdcpLevel",
        "maxHdcpLevel",
        "version",
        "systemId"
    )

    fun summarize(): String {
        return buildString {
            appendLine(summarizeScheme(C.WIDEVINE_UUID))
            appendLine()
            append(summarizeScheme(C.CLEARKEY_UUID))
        }
    }

    fun summarizeScheme(uuid: UUID): String {
        val name = DrmSchemeLabels.nameFor(uuid)
        val supported = try {
            MediaDrm.isCryptoSchemeSupported(uuid)
        } catch (error: Throwable) {
            return "$name: scheme query failed (${error.javaClass.simpleName})"
        }
        if (!supported) {
            return "$name: not on this device"
        }
        val mediaDrm = try {
            MediaDrm(uuid)
        } catch (_: UnsupportedSchemeException) {
            return "$name: MediaDrm open failed"
        }
        try {
            val properties = QUERY_PROPERTIES.joinToString("\n") { key ->
                "$key: ${readProperty(mediaDrm, key)}"
            }
            return "$name\n$uuid\n$properties"
        } finally {
            @Suppress("DEPRECATION")
            mediaDrm.release()
        }
    }

    private fun readProperty(mediaDrm: MediaDrm, key: String): String {
        return try {
            val value = mediaDrm.getPropertyString(key)
            if (value.isNullOrBlank()) "n/a" else value
        } catch (_: Exception) {
            "n/a"
        }
    }
}
