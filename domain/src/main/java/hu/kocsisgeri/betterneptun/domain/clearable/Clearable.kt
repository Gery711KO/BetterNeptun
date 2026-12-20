package hu.kocsisgeri.betterneptun.domain.clearable

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Interface representing a component that can be cleared or reset to its initial state.
 *
 */
interface Clearable {

    /**
     * Clears the state and all registered clearable resources of the object.
     *
     * @param scope The [CoroutineScope] in which the clearing operations will be performed.
     */
    suspend fun clear(scope: CoroutineScope)
}
