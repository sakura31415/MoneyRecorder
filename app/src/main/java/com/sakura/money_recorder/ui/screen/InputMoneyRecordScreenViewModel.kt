package com.sakura.money_recorder.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.sakura.money_recorder.data.MoneyRecordRepository
import com.sakura.money_recorder.data.MoneyRecordUiState
import com.sakura.money_recorder.data.toMoneyRecord
import com.sakura.money_recorder.getNowMillis

class InputMoneyRecordScreenViewModel(
    private val moneyRecordRepository: MoneyRecordRepository
) : ViewModel() {
    var onceExecute by mutableStateOf(true)

    var moneyRecordUiState by mutableStateOf(MoneyRecordUiState()) //可変変数の定義
        private set

    init { //初期化
        moneyRecordUiState = MoneyRecordUiState(time = getNowMillis()) //時刻を現在時刻に設定
    }

    fun updateMoneyRecordUiState(newMoneyRecordUiState: MoneyRecordUiState) { //変更する際の関数
        moneyRecordUiState = newMoneyRecordUiState
    }


    suspend fun saveMoneyRecord() {
        if (onceExecute) {
            onceExecute = false
            moneyRecordRepository.insertItem(moneyRecordUiState.toMoneyRecord())
        }
    }
}