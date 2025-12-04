package com.sakura.money_recorder.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakura.money_recorder.data.MoneyRecordRepository
import com.sakura.money_recorder.data.toMoneyRecord
import com.sakura.money_recorder.data.toOriString
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class DataTransferScreenViewModel(
    private val moneyRecordRepository: MoneyRecordRepository
) : ViewModel() {
    var executeOnce by mutableStateOf(true)

    val preventDate = moneyRecordRepository.getAllItemsStream().map{ moneyRecordList ->
        moneyRecordList.joinToString(separator = "/") { it.toOriString() }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    var transferData by mutableStateOf("")
        private set

    fun updateTransferData(data: String) {
        transferData = data
    }

    suspend fun executeTransfer() {
        if (executeOnce) {
            executeOnce = false

            moneyRecordRepository.deleteAllItems()

            val moneyRecordStringList = transferData.split("/")
            moneyRecordStringList.forEach {
                moneyRecordRepository.insertItem(it.toMoneyRecord())
            }
        }
    }
}