package com.sakura.money_recorder.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sakura.money_recorder.AppTopBar
import com.sakura.money_recorder.AppViewModelProvider
import com.sakura.money_recorder.ConfirmButton
import com.sakura.money_recorder.DatePickerModal
import com.sakura.money_recorder.MoneyRecordItem
import com.sakura.money_recorder.convertMillisToDate
import com.sakura.money_recorder.data.MoneyRecordUiState
import com.sakura.money_recorder.data.categoryList
import com.sakura.money_recorder.data.isValid
import com.sakura.money_recorder.data.toMoneyRecord
import com.sakura.money_recorder.getNowMillis
import com.sakura.money_recorder.ui.navigation.NavigationDestination
import kotlinx.coroutines.launch

object InputMoneyRecordScreenDestination : NavigationDestination {
    override val route = "input_money_record"
}

@Composable
fun InputMoneyRecordScreen(
    viewModel: InputMoneyRecordScreenViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onBackButtonClicked: () -> Unit,
    ) {
    val coroutineScope = rememberCoroutineScope()

    InputMoneyRecordScreenBody(
        uiState = viewModel.moneyRecordUiState,
        onUiStateChanged = viewModel::updateMoneyRecordUiState,

        onBackButtonClicked = onBackButtonClicked,
        onSaveButtonClicked = {
            coroutineScope.launch {
                viewModel.saveMoneyRecord()
                onBackButtonClicked()
            }
        }
    )
}

@Composable
private fun InputMoneyRecordScreenBody(
    uiState: MoneyRecordUiState = MoneyRecordUiState(),
    onBackButtonClicked: () -> Unit = {}, //戻るボタンが押されたときの関数
    onUiStateChanged: (MoneyRecordUiState) -> Unit = {}, //UiStateが変更されたときの関数
    onSaveButtonClicked: () -> Unit = {} //記録ボタンが押されたときの関数
) {
    Scaffold(
        topBar = {
            AppTopBar(
                titleText = "記録",
                canBack = true,
                onBackButtonClicked = onBackButtonClicked
            )
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                //編集画面を作るときも同じレイアウトを使用するため関数化
                MoneyRecordInputField(
                    uiState = uiState,
                    onUiStateChanged = onUiStateChanged
                )

                Spacer(Modifier.weight(1f))

                HorizontalDivider()

                //記入例を表示、MoneyRecordItemを活用
                Column(Modifier.padding(vertical = 8.dp)) {
                    Text("記録例：")
                    if (uiState.isValid())
                        MoneyRecordItem(uiState.toMoneyRecord(), onClicked = {})
                    else
                        Text("記録内容が正しくありません。")
                }

                Spacer(Modifier.height(8.dp))

                //記録ボタン
                ConfirmButton(
                    enabled = uiState.isValid(),
                    text = "記録",
                    onClicked = onSaveButtonClicked
                )
            }
        }
    }
}

@Composable
fun MoneyRecordInputField(
    uiState: MoneyRecordUiState,
    onUiStateChanged: (MoneyRecordUiState) -> Unit,
) {
    var datePickerOpened by remember { mutableStateOf(false) }

    //金額入力
    OutlinedTextField(
        value = uiState.input,
        onValueChange = { onUiStateChanged(uiState.copy(input = it)) }, label = { Text("金額") },
        singleLine = true,
        keyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = KeyboardType.Number
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    )

    HorizontalDivider()

    //ボタンだけでなくフィールド全体でタップを感知
    Column(
        Modifier.clickable(
            onClick = { onUiStateChanged(uiState.copy(sign = uiState.sign * -1)) }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .height(50.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "マイナス/プラス")
            Spacer(Modifier.weight(1f))
            Switch( //収入か支出かをボタンで管理
                checked = uiState.sign != -1,
                onCheckedChange = { onUiStateChanged(uiState.copy(sign = uiState.sign * -1)) }
            )
        }
    }

    HorizontalDivider()


    //日付入力
    Column(
        modifier = Modifier.clickable(
            onClick = { datePickerOpened = true }
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .height(50.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "年月日：",
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = convertMillisToDate(uiState.time),
            )
        }
    }

    HorizontalDivider()

    //カテゴリ選択
    Column(
        modifier = Modifier
            .padding(vertical = 4.dp)
    ) {
        Text(text = "カテゴリ：")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            categoryList.forEach { category ->
                FilterChip(
                    onClick = {
                        if (category.name == uiState.category) {
                            onUiStateChanged(uiState.copy(category = "その他"))
                        } else {
                            onUiStateChanged(uiState.copy(category = category.name))
                        }
                    },
                    selected = category.name == uiState.category,
                    label = { Text(text = category.name) },
                    leadingIcon = {
                        Icon(
                            imageVector = category.image,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                )
            }
        }
    }

    HorizontalDivider()


    //メモ欄
    OutlinedTextField(
        value = uiState.memo,
        onValueChange = { onUiStateChanged(uiState.copy(memo = it)) },
        label = { Text(text = "メモ") },
        keyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = KeyboardType.Text
        ),
        modifier = Modifier
            .padding(bottom = 8.dp)
            .fillMaxWidth()
    )

    HorizontalDivider()

    //日付選択ポップアップ ポップアップはどこでもよい(と思う)
    if (datePickerOpened) {
        DatePickerModal(
            onDateSelected = {
                onUiStateChanged(uiState.copy(time = it!!))
            },
            onDismiss = { datePickerOpened = false }
        )
    }
}

//Preview -----------------------------------------

@Preview
@Composable
private fun PreviewScreenInput(
) {
    InputMoneyRecordScreenBody(
        uiState = MoneyRecordUiState(
            time = getNowMillis(),
            category = "食費",
            memo = "コンビニ",
            sign = -1,
            input = "100"
        )
    )
}