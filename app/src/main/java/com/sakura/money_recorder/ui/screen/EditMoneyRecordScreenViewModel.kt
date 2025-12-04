package com.sakura.money_recorder.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakura.money_recorder.data.MoneyRecordRepository
import com.sakura.money_recorder.data.MoneyRecordUiState
import com.sakura.money_recorder.data.toMoneyRecord
import com.sakura.money_recorder.data.toMoneyRecordUiState
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EditMoneyRecordScreenViewModel(
    savedStateHandle: SavedStateHandle, //画面遷移でデータを受け取るときに必要
    private val moneyRecordRepository: MoneyRecordRepository,
) : ViewModel() {
    private val moneyRecordId: Int = checkNotNull(savedStateHandle["moneyRecordId"]) //このように受け取る

    var moneyRecordUiState by mutableStateOf(MoneyRecordUiState()) //定義だけ
        private set

    init { //取得する
        viewModelScope.launch {
            moneyRecordUiState = moneyRecordRepository.getItemStream(moneyRecordId)
                .filterNotNull()
                .first()
                .toMoneyRecordUiState()
        }
    }

    fun updateMoneyRecordUiState(uiState: MoneyRecordUiState) {
        moneyRecordUiState = uiState
    }

    suspend fun saveMoneyRecord() {
        moneyRecordRepository.updateItem(moneyRecordUiState.toMoneyRecord())
    }

    suspend fun deleteMoneyRecord() {
        moneyRecordRepository.deleteItemById(moneyRecordUiState.id)
    }
}