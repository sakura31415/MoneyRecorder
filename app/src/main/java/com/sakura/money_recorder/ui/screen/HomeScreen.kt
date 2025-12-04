package com.sakura.money_recorder.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sakura.money_recorder.AppTopBar
import com.sakura.money_recorder.AppViewModelProvider
import com.sakura.money_recorder.MoneyRecordGroupItem
import com.sakura.money_recorder.convertMillisToYearMonth
import com.sakura.money_recorder.data.MoneyRecordGroup
import com.sakura.money_recorder.data.categoryList
import com.sakura.money_recorder.data.moneyRecordGroupListForTest
import com.sakura.money_recorder.formatYen
import com.sakura.money_recorder.getNowMillis
import com.sakura.money_recorder.ui.navigation.NavigationDestination

object HomeScreenDestination : NavigationDestination {
    override val route = "home"
}

@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onMenuDataTransferButtonClicked: () -> Unit = {},
    onAddRecordButtonClicked: () -> Unit,
    onToCategoryButtonClicked: () -> Unit,
    onMoneyRecordItemClicked: (Int) -> Unit,
) {
    val moneyRecordGroupMonthList by viewModel.moneyRecordGroupMonthList.collectAsState()

    HomeScreenBody(
        selectedNavIndex = viewModel.selectedNavigationItem,
        onNavigationItemSelected = { viewModel.updateSelectedNavigationItem(it) },

        moneyRecordGroupList = moneyRecordGroupMonthList,
        onMoneyRecordItemClicked = onMoneyRecordItemClicked,

        onMenuDataTransferButtonClicked = onMenuDataTransferButtonClicked,
        onAddRecordButtonClicked = onAddRecordButtonClicked,
        onToCategoryButtonClicked = onToCategoryButtonClicked
    )
}

@Composable
private fun HomeScreenBody(
    selectedNavIndex: Int = 0,
    onNavigationItemSelected: (Int) -> Unit = {},

    moneyRecordGroupList: List<MoneyRecordGroup> = listOf(),
    onMoneyRecordItemClicked: (Int) -> Unit = {},

    onMenuDataTransferButtonClicked: () -> Unit = {},
    onAddRecordButtonClicked: () -> Unit = {},
    onToCategoryButtonClicked: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            AppTopBar(titleText = "お小遣い帳", canMenu = true, onMenuDataTransferButtonClicked = onMenuDataTransferButtonClicked)
        },
        bottomBar = {
            val items = listOf("ホーム", "残高", "履歴") //下のナビゲーションバーの要素リスト
            val icons = listOf(                       //アイコンリスト
                Icons.Outlined.Home,
                Icons.Outlined.CreditCard,
                Icons.Outlined.History,
            )
            val selectedIcons = listOf(                //選択されたときのアイコンリスト
                Icons.Filled.Home,
                Icons.Filled.CreditCard,
                Icons.Filled.History,
            )
            NavigationBar {
                items.forEachIndexed { index, itemName ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = if (index == selectedNavIndex) selectedIcons[index] else icons[index],
                                contentDescription = null
                            )
                        },
                        label = { Text(text = itemName) },
                        selected = index == selectedNavIndex,
                        onClick = { onNavigationItemSelected(index) }
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddRecordButtonClicked
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            }
        },
    ) { innerPadding -> //戻り値をinnerPaddingに指定
        Column(Modifier.padding(innerPadding)) {
            if (selectedNavIndex == 0) { //ホーム

            }
            else if (selectedNavIndex == 1) { //残高
                Column(
                    modifier = Modifier.padding(16.dp) //いい感じにスペーシング
                ) {
                    Text(text = " 総額 ")
                    Row {
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = formatYen(moneyRecordGroupList.sumOf { it.moneyRecordList.sumOf { moneyRecord -> moneyRecord.amount } }),
                            style = MaterialTheme.typography.headlineLarge
                        )
                    }
                    HorizontalDivider(Modifier.padding(bottom = 16.dp))

                    //今月のGroupの取得
                    val moneyRecordGroupListNowMonth = moneyRecordGroupList.find {
                        it.name == convertMillisToYearMonth(getNowMillis())
                    }?.moneyRecordList //見つからなかった時ための"?." これはList?になる

                    //月別の収入支出
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row {
                                Text("月別の収入、支出")
                            }
                            Text(
                                text = "今月：${convertMillisToYearMonth(getNowMillis())}",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            HorizontalDivider(Modifier.padding(bottom = 8.dp))
                            Row {
                                Spacer(Modifier.width(8.dp))
                                Text("収入")
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = formatYen(
                                        moneyRecordGroupListNowMonth
                                            ?.filter { it.amount >= 0 }
                                            ?.sumOf { it.amount } ?: 0, //もしListが見つからなかったら0となるように
                                    ),
                                )
                            }
                            Row {
                                Spacer(Modifier.width(8.dp))
                                Text("支出")
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = formatYen(
                                        moneyRecordGroupListNowMonth
                                            ?.filter { it.amount <= 0 }
                                            ?.sumOf { it.amount } ?: 0,
                                    ),
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row {
                                Spacer(Modifier.width(8.dp))
                                Text("総計")
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = formatYen(
                                        moneyRecordGroupListNowMonth?.sumOf { it.amount } ?: 0,
                                    ),
                                )
                            }
                        }
                    }

                    //スペースをあける
                    Spacer(Modifier.height(16.dp))

                    //カテゴリー別の収入支出
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                onClick = onToCategoryButtonClicked
                            )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row {
                                Text("カテゴリ別の収入、支出")
                                Spacer(Modifier.weight(1f))
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = null
                                )
                            }
                            Text(
                                text = "今月：${convertMillisToYearMonth(getNowMillis())}",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            HorizontalDivider(Modifier.padding(bottom = 8.dp))
                            LazyColumn {
                                items(
                                    items = categoryList,
                                    key = { it.name }
                                ) { category ->
                                    Row {
                                        Spacer(Modifier.width(8.dp))
                                        Text(category.name)
                                        Spacer(Modifier.weight(1f))
                                        Text(
                                            text = formatYen(
                                                moneyRecordGroupListNowMonth
                                                    ?.filter { it.category == category.name }
                                                    ?.sumOf { it.amount } ?: 0,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else if (selectedNavIndex == 2) { //履歴
                LazyColumn { //可変のリストにはこのLazyColumnを使う
                    items(
                        items = moneyRecordGroupList,
                        key = { it.name } //これを指定することで処理軽減になる
                    ) { group ->
                        MoneyRecordGroupItem(
                            moneyRecordGroup = group,
                            onClicked = { onMoneyRecordItemClicked(it) }
                        )
                    }
                }
            }
        }
    }
}

//Preview -----------------------------------------

@Preview
@Composable
fun PreviewHomeScreen() {
    HomeScreenBody(
        selectedNavIndex = 1,
        moneyRecordGroupList = moneyRecordGroupListForTest
    )
}