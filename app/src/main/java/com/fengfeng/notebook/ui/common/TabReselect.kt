package com.fengfeng.notebook.ui.common

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** 再次点击当前底部标签时广播：列表回到顶部并刷新 */
object TabReselect {
    private val _events = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    fun emit() {
        _events.tryEmit(Unit)
    }
}
