package com.sakura.money_recorder.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakura.money_recorder.convertMillisToYearMonth
import com.sakura.money_recorder.data.MoneyRecordGroup
import com.sakura.money_recorder.data.MoneyRecordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class TableByCategoryScreenViewModel(
    private val moneyRecordRepository: MoneyRecordRepository
) : ViewModel() {
    val moneyRecordGroupMonthList: StateFlow<List<MoneyRecordGroup>> =
        moneyRecordRepository.getAllItemsStream().map { moneyRecordList ->
            moneyRecordList
                .groupBy { convertMillisToYearMonth(it.time) }
                .map {
                    MoneyRecordGroup(
                        name = it.key,
                        moneyRecordList = it.value
                    )
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf()
        )
}