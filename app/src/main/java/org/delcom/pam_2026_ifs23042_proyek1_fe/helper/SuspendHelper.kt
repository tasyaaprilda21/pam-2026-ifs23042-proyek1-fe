package org.delcom.pam_2026_ifs23042_proyek1_fe.helper

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun <T> withIO(block: suspend () -> T): T {
    return withContext(Dispatchers.IO) {
        block()
    }
}