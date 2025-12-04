package com.sakura.money_recorder.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sakura.money_recorder.AppTopBar
import com.sakura.money_recorder.AppViewModelProvider
import com.sakura.money_recorder.ConfirmButton
import com.sakura.money_recorder.OriginalAlertDialog
import com.sakura.money_recorder.ui.navigation.NavigationDestination
import com.sakura.money_recorder.ui.theme.MoneyRecorderTheme
import kotlinx.coroutines.launch

object DataTransferScreenDestination : NavigationDestination {
    override val route = "data_transfer"
}

@Composable
fun DataTransferScreen(
    onBackButtonClicked: () -> Unit = {},
    viewModel: DataTransferScreenViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val preventData by viewModel.preventDate.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()


    DataTransferScreenBody(
        onBackButtonClicked = onBackButtonClicked,
        onCopyButtonClicked = {

            clipboardManager.setText(AnnotatedString(preventData))
        },
        onTransferConfirmed = {
            coroutineScope.launch {
                viewModel.executeTransfer()
            }
        },

        preventData = preventData,
        transferData = viewModel.transferData,
        updateTransferData = viewModel::updateTransferData,
    )
}

@Composable
private fun DataTransferScreenBody(
    onBackButtonClicked: () -> Unit = {},
    onCopyButtonClicked: () -> Unit = {},
    onTransferConfirmed: () -> Unit = {},

    preventData: String = "",
    transferData: String = "",
    updateTransferData: (String) -> Unit = {},
) {
    Scaffold(
        topBar = {
            AppTopBar(
                titleText = "データ移行",
                canBack = true,
                onBackButtonClicked = onBackButtonClicked
            )
        }
    ) { innerPadding ->
        var alertOpened by remember {mutableStateOf(false)}

        Column(
            Modifier.padding(innerPadding)
        ) {
            Column(
                Modifier.padding(16.dp)
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    value = preventData,
                    onValueChange = {},
                    label = { Text("このアプリのデータ") },
                    maxLines = 1
                )
                ConfirmButton(
                    text = "コピー",
                    onClicked = onCopyButtonClicked
                )
                Spacer(Modifier.padding(32.dp))
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    value = transferData,
                    onValueChange = {updateTransferData(it)},
                    label = { Text("引き継ぐデータ") },
                    maxLines = 1
                )
                ConfirmButton(
                    text = "引き継ぎ",
                    onClicked = {alertOpened = true}
                )
            }

            //削除確認ダイアログ
            if(alertOpened){
                OriginalAlertDialog(
                    onDismissRequest = { alertOpened = false },
                    onConfirmation = {
                        alertOpened = false
                        onTransferConfirmed()
                    },
                    dialogTitle = "引き継ぎ",
                    dialogText = "引き継ぐとこのアプリに今あるデータはすべて削除されます。元に戻せません",
                    confirmButtonText = "引き継ぎ"
                )
            }
        }
    }
}


@Preview
@Composable
private fun ScreenPreview() {
    MoneyRecorderTheme {
        DataTransferScreenBody()
    }
}

