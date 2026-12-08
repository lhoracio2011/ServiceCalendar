package app.servicecalendar.backup

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class SyncVersion(
    val versionId: String,
    val parentVersionId: String?,
    val createdAt: String,
    val snapshotJson: String,
    val formatVersion: Int = 1,
)

object SyncVersionCodec {

    private val json = Json {
        ignoreUnknownKeys = false
        encodeDefaults = true
    }

    fun encode(version: SyncVersion): String =
        json.encodeToString(
            SyncVersion.serializer(),
            version,
        )

    fun decode(content: String): SyncVersion {
        val version = json.decodeFromString(
            SyncVersion.serializer(),
            content,
        )

        require(version.formatVersion == 1)
        require(version.versionId.isNotBlank())
        require(version.parentVersionId != version.versionId)
        require(version.snapshotJson.isNotBlank())

        return version
    }
}
