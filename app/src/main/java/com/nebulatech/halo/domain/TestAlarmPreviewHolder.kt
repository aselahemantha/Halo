package com.nebulatech.halo.domain

import com.nebulatech.halo.domain.model.Alarm
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TestAlarmPreviewHolder @Inject constructor() {
    @Volatile
    var previewAlarm: Alarm? = null
}
