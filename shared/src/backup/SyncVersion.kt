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
object SyncConflictDetector {

    fun findHeads(
        versions: List<SyncVersion>,
    ): List<SyncVersion> {
        val unique = versions.distinctBy { it.versionId }

        require(versions.groupBy { it.versionId }
            .values.all { it.distinct().size == 1 })

        val byId = unique.associateBy { it.versionId }

        for (version in unique) {
            val visited = mutableSetOf<String>()
            var current: SyncVersion? = version

            while (current != null) {
                val node = current
                require(visited.add(node.versionId))

                val parent = node.parentVersionId
                current = if (parent == null) {
                    null
                } else {
                    requireNotNull(byId[parent])
                }
            }
        }

        val parentIds = unique.mapNotNull {
            it.parentVersionId
        }.toSet()

        return unique.filter {
            it.versionId !in parentIds
        }
    }

    fun hasConflict(
        versions: List<SyncVersion>,
    ): Boolean {
        return findHeads(versions).size > 1
    }
}
