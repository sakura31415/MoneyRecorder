package com.sakura.money_recorder

import android.app.Application
import android.content.Context
import com.sakura.money_recorder.data.MoneyRecordDatabase
import com.sakura.money_recorder.data.MoneyRecordRepository
import com.sakura.money_recorder.data.OfflineMoneyRecordsRepository

class MoneyRecorderApplication: Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }

    interface AppContainer {
        val moneyRecordRepository: MoneyRecordRepository
    }

    class AppDataContainer(private val context: Context) : AppContainer {
        override val moneyRecordRepository: MoneyRecordRepository by lazy {
            OfflineMoneyRecordsRepository(MoneyRecordDatabase.getDatabase(context).moneyRecordDao())
        }
    }
}