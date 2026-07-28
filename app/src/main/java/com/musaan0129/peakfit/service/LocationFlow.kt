package com.musaan0129.peakfit.service

import android.location.Location
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow

object LocationFlow {
    val locationFlow = MutableSharedFlow<Location>(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
}