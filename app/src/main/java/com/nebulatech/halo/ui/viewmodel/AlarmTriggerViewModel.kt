package com.nebulatech.halo.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nebulatech.halo.data.repository.UserPreferencesRepository
import com.nebulatech.halo.domain.TestAlarmPreviewHolder
import com.nebulatech.halo.domain.model.Alarm
import com.nebulatech.halo.domain.repository.AlarmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AlarmTriggerViewModel @Inject constructor(
    private val repository: AlarmRepository,
    userPreferencesRepository: UserPreferencesRepository,
    private val testAlarmPreviewHolder: TestAlarmPreviewHolder,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _alarm = MutableStateFlow<Alarm?>(null)
    val alarm: StateFlow<Alarm?> = _alarm.asStateFlow()

    val snoozeDuration: StateFlow<Int> = userPreferencesRepository.snoozeDuration
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 5
        )

    fun loadAlarm(alarmId: String) {
        viewModelScope.launch {
            if (alarmId == "preview") {
                _alarm.value = testAlarmPreviewHolder.previewAlarm
                return@launch
            }
            val id = alarmId.toLongOrNull() ?: return@launch
            _alarm.value = repository.getAlarmById(id)
        }
    }
}
