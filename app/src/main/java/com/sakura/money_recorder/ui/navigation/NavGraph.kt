package com.sakura.money_recorder.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sakura.money_recorder.ui.screen.DataTransferScreen
import com.sakura.money_recorder.ui.screen.DataTransferScreenDestination
import com.sakura.money_recorder.ui.screen.EditMoneyRecordScreen
import com.sakura.money_recorder.ui.screen.EditMoneyRecordScreenDestination
import com.sakura.money_recorder.ui.screen.HomeScreen
import com.sakura.money_recorder.ui.screen.HomeScreenDestination
import com.sakura.money_recorder.ui.screen.InputMoneyRecordScreen
import com.sakura.money_recorder.ui.screen.InputMoneyRecordScreenDestination
import com.sakura.money_recorder.ui.screen.TableByCategoryScreen
import com.sakura.money_recorder.ui.screen.TableByCategoryScreenDestination

interface NavigationDestination {
    val route: String
}

@Composable
fun MoneyRecorderNavHost(
    navController: NavHostController,
){
    NavHost(
        navController = navController,
        startDestination = HomeScreenDestination.route
    ) {
        composable(route = HomeScreenDestination.route) { //ホーム画面
            HomeScreen(
                onAddRecordButtonClicked = {
                    navController.navigate(InputMoneyRecordScreenDestination.route)
                },
                onMoneyRecordItemClicked = {
                    navController.navigate("${EditMoneyRecordScreenDestination.route}/$it")
                },
                onToCategoryButtonClicked = {
                    navController.navigate(TableByCategoryScreenDestination.route)
                },
                onMenuDataTransferButtonClicked = {
                    navController.navigate(
                        DataTransferScreenDestination.route
                    )
                }
            )
        }
        composable(route = InputMoneyRecordScreenDestination.route) { //記録画面
            InputMoneyRecordScreen(
                onBackButtonClicked = {
                    navController.navigateUp()
                }
            )
        }
        composable(
            route = "${EditMoneyRecordScreenDestination.route}/{moneyRecordId}",
            arguments = listOf(navArgument("moneyRecordId") { type = NavType.IntType })
        ) {
            EditMoneyRecordScreen(
                onBackButtonClicked = {
                    navController.navigateUp()
                }
            )
        }
        composable(route = TableByCategoryScreenDestination.route) { // 月別テーブル
            TableByCategoryScreen(
                onBackButtonClicked = { navController.navigateUp() },
                onMoneyRecordClicked = { navController.navigate("${EditMoneyRecordScreenDestination.route}/${it}") },
            )
        }
        composable(route = DataTransferScreenDestination.route) {
            DataTransferScreen(
                onBackButtonClicked = { navController.navigateUp() },
            )
        }
    }
}