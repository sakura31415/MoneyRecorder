package com.sakura.money_recorder.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakura.money_recorder.convertMillisToYearMonth
import com.sakura.money_recorder.data.MoneyRecordGroup
import com.sakura.money_recorder.data.MoneyRecordRepository
import com.sakura.money_recorder.data.moneyRecordGroupListForTest
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeScreenViewModel(
    private val moneyRecordRepository: MoneyRecordRepository
) : ViewModel() {
    //NavigationBar関連 -----------------------------------------------------------------------------
    var selectedNavigationItem by mutableIntStateOf(0) //可変変数の定義
        private set                                           //ViewModelでのみ変更可能

    fun updateSelectedNavigationItem(i: Int) {                //変更する際の関数
        selectedNavigationItem = i
    }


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
            initialValue = moneyRecordGroupListForTest
        )
}