package com.sakura.money_recorder.ui.screen

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sakura.money_recorder.AppTopBar
import com.sakura.money_recorder.AppViewModelProvider
import com.sakura.money_recorder.MoneyRecordItem
import com.sakura.money_recorder.data.MoneyRecordGroup
import com.sakura.money_recorder.data.categoryList
import com.sakura.money_recorder.data.moneyRecordGroupListForTest
import com.sakura.money_recorder.formatYen
import com.sakura.money_recorder.ui.navigation.NavigationDestination

object TableByCategoryScreenDestination : NavigationDestination {
    override val route = "table_by_month"
}

@Composable
fun TableByCategoryScreen(
    viewModel: TableByCategoryScreenViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onBackButtonClicked: () -> Unit = {},
    onMoneyRecordClicked: (Int) -> Unit = {},
) {
    val moneyRecordGroupMonthList by viewModel.moneyRecordGroupMonthList.collectAsState()

    TableByCategoryScreenBody(
        moneyRecordGroupMonthList = moneyRecordGroupMonthList.sortedBy { it.name },
        onBackButtonClicked = onBackButtonClicked,
        onMoneyRecordClicked = onMoneyRecordClicked
    )
}

@Composable
private fun TableByCategoryScreenBody(
    moneyRecordGroupMonthList: List<MoneyRecordGroup> = moneyRecordGroupListForTest.sortedBy { it.name },
    onBackButtonClicked: () -> Unit = {},
    onMoneyRecordClicked: (Int) -> Unit = {},
) {
    Scaffold(
        topBar = {
            AppTopBar(
                titleText = "カテゴリ別記録",
                canBack = true,
                onBackButtonClicked = onBackButtonClicked
            )
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            if (moneyRecordGroupMonthList.isEmpty()) return@Column

            var page by remember { mutableIntStateOf(0) }
            val grossPage = moneyRecordGroupMonthList.size - 1 - page
            val nowMonthGroup = moneyRecordGroupMonthList[grossPage]
            Column(
                Modifier.padding(16.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (grossPage != 0)
                        IconButton( //戻る
                            onClick = { page += 1 }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChevronLeft,
                                contentDescription = null
                            )
                        } else {
                        Spacer(Modifier.width(48.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = nowMonthGroup.name,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.weight(1f))
                    if (grossPage != moneyRecordGroupMonthList.size - 1)
                        IconButton( //進む
                            onClick = { page -= 1 }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null
                            )
                        } else {
                        Spacer(Modifier.width(48.dp))
                    }
                }
                HorizontalDivider()
                Row(Modifier.height(64.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("収入")
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "+${
                                    formatYen(nowMonthGroup.moneyRecordList.filter { it.amount >= 0 }
                                        .sumOf { it.amount })
                                }",
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                    VerticalDivider(Modifier.padding(2.dp))
                    Column(Modifier.weight(1f)) {
                        Text("支出")
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = formatYen(nowMonthGroup.moneyRecordList.filter { it.amount <= 0 }
                                    .sumOf { it.amount }),
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                }
                HorizontalDivider()

            }
            Column {
                LazyColumn {
                    items(
                        items = categoryList,
                        key = { it.name }
                    ) { category ->
                        var expanded by remember { mutableStateOf(false) }
                        val recordsFiltered =
                            nowMonthGroup.moneyRecordList.filter { it.category == category.name }
                        Column(
                            Modifier.clickable(
                                onClick = { expanded = !expanded }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceContainer)
                                    .padding(vertical = 4.dp, horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = category.image,
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(category.name)
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = formatYen(recordsFiltered.sumOf { it.amount }),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Spacer(Modifier.width(4.dp))
                                if (!expanded)
                                    Icon(
                                        imageVector = Icons.Filled.ExpandMore,
                                        contentDescription = null
                                    )
                                else
                                    Spacer(Modifier.width(32.dp))
                            }
                        }

                        if (expanded) {
                            Column(
                                Modifier.padding(horizontal = 16.dp)
                            ) {
                                recordsFiltered.forEach { moneyRecord ->
                                    MoneyRecordItem(
                                        moneyRecord = moneyRecord,
                                        onClicked = { onMoneyRecordClicked(moneyRecord.id) }
                                    )
                                }
                            }

                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }

            }
        }
    }
}

//Preview ------------------------------------------------------------------------------------------
@Preview
@Composable
fun ScreenPreviewCategory() {
    TableByCategoryScreenBody()
}