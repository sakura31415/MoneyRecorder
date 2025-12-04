package com.sakura.money_recorder.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sakura.money_recorder.AppTopBar
import com.sakura.money_recorder.AppViewModelProvider
import com.sakura.money_recorder.ConfirmButton
import com.sakura.money_recorder.MoneyRecordItem
import com.sakura.money_recorder.OriginalAlertDialog
import com.sakura.money_recorder.data.MoneyRecordUiState
import com.sakura.money_recorder.data.isValid
import com.sakura.money_recorder.data.toMoneyRecord
import com.sakura.money_recorder.ui.navigation.NavigationDestination
import kotlinx.coroutines.launch

object EditMoneyRecordScreenDestination : NavigationDestination {
    override val route = "edit_money_record_screen"
}

@Composable
fun EditMoneyRecordScreen(
    viewModel: EditMoneyRecordScreenViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onBackButtonClicked: () -> Unit = {},
) {
    val coroutineScope = rememberCoroutineScope()

    EditMoneyRecordScreenBody(
        uiState = viewModel.moneyRecordUiState,
        onUiStateChanged = viewModel::updateMoneyRecordUiState,
        onSaveButtonClicked = {
            coroutineScope.launch {
                viewModel.saveMoneyRecord()
                onBackButtonClicked()
            }
        },
        onDeleteConfirmed = {
            coroutineScope.launch {
                viewModel.deleteMoneyRecord()
                onBackButtonClicked()
            }
        },
        onBackButtonClicked = onBackButtonClicked
    )
}

@Composable
private fun EditMoneyRecordScreenBody(
    uiState: MoneyRecordUiState = MoneyRecordUiState(),
    onUiStateChanged: (MoneyRecordUiState) -> Unit = {},
    onSaveButtonClicked: () -> Unit = {},
    onDeleteConfirmed: () -> Unit = {},
    onBackButtonClicked: () -> Unit = {},
    ) {
    var deleteDialogOpened by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                titleText = "編集",
                canBack = true,
                onBackButtonClicked = onBackButtonClicked
            )
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                MoneyRecordInputField(
                    uiState = uiState,
                    onUiStateChanged = onUiStateChanged
                )

                Spacer(Modifier.weight(1f))

                HorizontalDivider()

                Column(Modifier.padding(vertical = 8.dp)) {
                    Text("記録例：")
                    if (uiState.isValid())
                        MoneyRecordItem(uiState.toMoneyRecord(), onClicked = {})
                    else
                        Text("記録内容が正しくありません。")
                }

                Spacer(Modifier.height(8.dp))

                //決定ボタン
                ConfirmButton(
                    enabled = uiState.isValid(),
                    text = "保存",
                    onClicked = onSaveButtonClicked
                )

                //削除ボタン
                OutlinedButton(
                    onClick = { deleteDialogOpened = true },
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Text("削除")
                }
            }


            //削除確認ダイアログ
            if (deleteDialogOpened) {
                OriginalAlertDialog(
                    onDismissRequest = { deleteDialogOpened = false },
                    onConfirmation = {
                        deleteDialogOpened = false
                        onDeleteConfirmed()
                    },
                    dialogTitle = "削除",
                    dialogText = "この記録を削除しますか？この操作は元に戻せません。",
                    confirmButtonText = "削除"
                )
            }
        }
    }


}

//@Preview -----------------------------------------------------------------------------------------
@Preview
@Composable
private fun ScreenPreviewEdit() {
    EditMoneyRecordScreenBody()
}