package app.servicecalendar.backup

object SyncMerge {

    private class Conflict : Exception()

    private fun <T> choose(
        base: T,
        local: T,
        remote: T,
    ): T = when {
        local == remote -> local
        local == base -> remote
        remote == base -> local
        else -> throw Conflict()
    }

    private fun <K, T> mergeRows(
        base: List<T>,
        local: List<T>,
        remote: List<T>,
        key: (T) -> K,
    ): List<T> {
        val b = base.associateBy(key)
        val l = local.associateBy(key)
        val r = remote.associateBy(key)

        return (b.keys + l.keys + r.keys)
            .mapNotNull { id ->
                choose(b[id], l[id], r[id])
            }
    }

    private data class EntryKey(
        val date: String,
        val placeId: Long,
    )

    private data class EntryContent(
        val scheduledCount: Long?,
        val lines: List<LineContent>,
    )

    private data class LineContent(
        val procedureId: Long,
        val quantity: Long,
        val amount: Long,
    )

    private fun entries(
        snapshot: BackupSnapshot,
    ): Map<EntryKey, EntryContent> {
        val lines = snapshot.workLines.groupBy {
            it.entryId
        }

        return snapshot.workEntries.associate { entry ->
            EntryKey(
                entry.localDate,
                entry.placeId,
            ) to EntryContent(
                entry.scheduledCount,
                lines[entry.id].orEmpty().map {
                    LineContent(
                        it.procedureId,
                        it.quantity,
                        it.appliedAmountMinor,
                    )
                }.sortedBy { it.procedureId },
            )
        }
    }

    fun merge(
        base: BackupSnapshot,
        local: BackupSnapshot,
        remote: BackupSnapshot,
    ): BackupSnapshot? {
        return try {
            if (
                validateSnapshot(base)
                    !is SnapshotValidationResult.Valid ||
                validateSnapshot(local)
                    !is SnapshotValidationResult.Valid ||
                validateSnapshot(remote)
                    !is SnapshotValidationResult.Valid
            ) return null

            // Catalog changes require separate reconciliation.
            if (
                base.procedures != local.procedures ||
                base.procedures != remote.procedures ||
                base.places != local.places ||
                base.places != remote.places ||
                base.placeRates != local.placeRates ||
                base.placeRates != remote.placeRates ||
                base.currencyCode != local.currencyCode ||
                base.currencyCode != remote.currencyCode
            ) return null

            val b = entries(base)
            val l = entries(local)
            val r = entries(remote)

            val mergedEntries =
                mutableListOf<WorkEntryDto>()

            val mergedLines =
                mutableListOf<WorkLineDto>()

            val keys = (b.keys + l.keys + r.keys)
                .sortedWith(
                    compareBy<EntryKey> { it.date }
                        .thenBy { it.placeId }
                )

            for (key in keys) {
                val content = choose(
                    b[key],
                    l[key],
                    r[key],
                ) ?: continue

                val id = mergedEntries.size.toLong() + 1

                mergedEntries.add(
                    WorkEntryDto(
                        id = id,
                        localDate = key.date,
                        placeId = key.placeId,
                        scheduledCount =
                            content.scheduledCount,
                    )
                )

                for (line in content.lines) {
                    mergedLines.add(
                        WorkLineDto(
                            entryId = id,
                            procedureId =
                                line.procedureId,
                            quantity = line.quantity,
                            appliedAmountMinor =
                                line.amount,
                        )
                    )
                }
            }

            val merged = remote.copy(
                schemaVersion =
                    BackupSnapshot.CURRENT_VERSION,
                createdAt = utcTimestamp(),
                workEntries = mergedEntries,
                workLines = mergedLines,
            )

            when (
                val result = validateSnapshot(merged)
            ) {
                is SnapshotValidationResult.Valid ->
                    result.snapshot

                is SnapshotValidationResult.Invalid ->
                    null
            }
        } catch (_: Conflict) {
            null
        }
    }
}
