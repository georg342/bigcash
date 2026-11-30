package com.bigcash.app.data

import com.bigcash.core.database.AppSettingDao
import com.bigcash.core.database.AppSettingEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Ordered marks on the ledger. Everything after the newest mark is the open span, everything between
 * two marks is a closed one. Stored as a plain setting row: marks are timestamps, nothing else.
 */
@Singleton
class CheckpointRepository @Inject constructor(
    private val dao: AppSettingDao,
    private val appNotifier: com.bigcash.app.notification.AppNotifier,
    @com.bigcash.app.di.IoDispatcher private val dispatcher: CoroutineDispatcher,
) {

    val marks: Flow<List<Long>> = dao.observeAll().map(::decode)

    suspend fun mark(at: Long = System.currentTimeMillis()) = withContext(dispatcher) {
        val current = decode(dao.getAll())
        if (current.isEmpty() || current.last() < at) {
            save(current + at)
            appNotifier.cancelCheckpointSummary()
        }
    }

    suspend fun remove(at: Long) = withContext(dispatcher) {
        save(decode(dao.getAll()).filterNot { it == at })
    }

    private suspend fun save(marks: List<Long>) {
        dao.upsert(
            AppSettingEntity(
                key = SettingsKeys.CHECKPOINTS,
                value = ValueCodec.encodeList(marks.sorted().map(Long::toString)),
            ),
        )
    }

    private fun decode(rows: List<AppSettingEntity>): List<Long> = rows
        .firstOrNull { it.key == SettingsKeys.CHECKPOINTS }
        ?.value
        ?.let(ValueCodec::decodeList)
        ?.mapNotNull(String::toLongOrNull)
        ?.sorted()
        .orEmpty()
}
