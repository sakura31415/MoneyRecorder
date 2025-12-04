package com.sakura.money_recorder

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sakura.money_recorder.ui.screen.DataTransferScreenViewModel
import com.sakura.money_recorder.ui.screen.EditMoneyRecordScreenViewModel
import com.sakura.money_recorder.ui.screen.HomeScreenViewModel
import com.sakura.money_recorder.ui.screen.InputMoneyRecordScreenViewModel
import com.sakura.money_recorder.ui.screen.TableByCategoryScreenViewModel

object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            HomeScreenViewModel(
                moneyRecordRepository = moneyRecorderApplication().container.moneyRecordRepository
            )
        }
        initializer {
            InputMoneyRecordScreenViewModel(
                moneyRecordRepository = moneyRecorderApplication().container.moneyRecordRepository
            )
        }
        initializer {
            EditMoneyRecordScreenViewModel(
                this.createSavedStateHandle(),
                moneyRecordRepository = moneyRecorderApplication().container.moneyRecordRepository
            )
        }
        initializer { //カテゴリ別テーブル
            TableByCategoryScreenViewModel(
                moneyRecordRepository = moneyRecorderApplication().container.moneyRecordRepository
            )
        }
        initializer {
            DataTransferScreenViewModel(
                moneyRecordRepository = moneyRecorderApplication().container.moneyRecordRepository
            )
        }
    }

    fun CreationExtras.moneyRecorderApplication(): MoneyRecorderApplication =
        (this[AndroidViewModelFactory.APPLICATION_KEY] as MoneyRecorderApplication)
}