package com.okto.notes.data

import kotlinx.coroutines.sync.Mutex

/** Shared by the UI and background snapshots in this process. */
object StorageLock { val mutex = Mutex() }
