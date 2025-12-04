package com.sakura.money_recorder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sakura.money_recorder.data.MoneyRecord
import com.sakura.money_recorder.data.MoneyRecordGroup
import kotlin.Boolean

//トップバー
@OptIn(ExperimentalMaterial3Api::class) //バージョンの条件指定のため必要
@Composable
fun AppTopBar( //引数を書く欄
    titleText: String, //上に表示される名前
    canBack: Boolean = false, //戻るボタンの有無設定 初期値はfalse
    onBackButtonClicked: () -> Unit = {}, //関数の引数、初期値は空の関数{}
    canMenu: Boolean = false,
    onMenuDataTransferButtonClicked: () -> Unit = {},
) {
    var menuExpanded by remember{ mutableStateOf(false) }

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary,
        ),
        title = { Text(titleText) },
        navigationIcon = {
            if (canBack)
                IconButton(
                    onClick = onBackButtonClicked
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = null
                    )
                }
        },
        actions = {
            Box(Modifier){
                if (canMenu) {
                    IconButton(
                        onClick = { menuExpanded = !menuExpanded } //Todo
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = null
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("データ移行") },
                            onClick = {
                                onMenuDataTransferButtonClicked()
                            }
                        )
                    }
                }
            }
        }
    )
}

//お金の記録の小アイテム
@Composable
fun MoneyRecordItem(
    moneyRecord: MoneyRecord,
    onClicked: (Int) -> Unit //Intを戻り値とする関数の代入式
) {
    Column(
        Modifier.clickable( //タップ時の処理を追加
            onClick = { onClicked(moneyRecord.id) }
        )
    ) {
        Row( //横ならべのボックス
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically //中央ぞろえ
        ) {
            Column(
                Modifier.weight(10f) //スペースを適度に開ける、割合が10
            ) {
                var titleText = moneyRecord.category
                if (moneyRecord.memo != "") titleText += " - ${moneyRecord.memo}"
                Text(
                    text = titleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis //文が多すぎるとき...となる
                )
                Text(convertMillisToDate(moneyRecord.time))
            }
            Spacer(Modifier.weight(1f)) //スペースを適度に開ける、割合が1
            Text(formatYen(moneyRecord.amount))
        }
    }

    //下線
    HorizontalDivider()
}

//お金の記録のグループアイテム
@Composable
fun MoneyRecordGroupItem(
    moneyRecordGroup: MoneyRecordGroup,
    onClicked: (Int) -> Unit,
) {
    if (moneyRecordGroup.moneyRecordList.isEmpty()) return //もし空リストの時クラッシュする可能性があるため

    Column {
        Spacer(Modifier.height(4.dp))

        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Text(
                text = moneyRecordGroup.name,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .fillMaxWidth()
            )
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
        ) {
            // moneyRecordGroupのなかのmoneyRecord一つ一つに対して処理を実行する関数
            moneyRecordGroup.moneyRecordList.forEach { moneyRecord -> //戻り値をmoneyRecordに指定
                MoneyRecordItem( //先ほどの小アイテム
                    moneyRecord = moneyRecord,
                    onClicked = onClicked, //関数の代入式 書いてはないがIntの引き渡しも行われている
                )
            }
        }
    }
}


//日付選択ポップアップ
@OptIn(ExperimentalMaterial3Api::class) //バージョン関連で必要
@Composable
fun DatePickerModal(
    onDateSelected: (Long?) -> Unit, //時間Long?を返す関数
    onDismiss: () -> Unit            //キャンセル時の関数
) {
    val datePickerState = rememberDatePickerState( //ポップアップの変数状態を保存する
        initialSelectedDateMillis = System.currentTimeMillis() //初期値として現在時刻
    )

    DatePickerDialog( //公式用意のポップアップ関数
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.selectedDateMillis)
                onDismiss()
            }) {
                Text("決定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取り消し")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

//場面下横長ボタン
@Composable
fun ConfirmButton(
    enabled: Boolean = true, //ボタンが押せるか
    text: String,
    onClicked: () -> Unit,
) {
    Button(
        enabled = enabled,
        onClick = onClicked,
        modifier = Modifier
            .padding()
            .fillMaxWidth() //横長
    ) {
        Text(
            text = text
        )
    }
}


//警告アラートポップアップテンプレート
@Composable
fun OriginalAlertDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    dialogText: String,
    confirmButtonText: String,
    icon: ImageVector = Icons.Default.Info,
) {
    AlertDialog(
        icon = {
            Icon(icon, contentDescription = null)
        },
        title = {
            Text(text = dialogTitle)
        },
        text = {
            Text(text = dialogText)
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                Text(confirmButtonText)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                }
            ) {
                Text("キャンセル")
            }
        }
    )
}