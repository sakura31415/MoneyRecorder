package com.sakura.money_recorder.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "money_records")
data class MoneyRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val time: Long, //日時記録
    val amount: Int, //金額
    val category: String = "その他", //カテゴリー
    val memo: String = "" //メモ
)

data class MoneyRecordGroup( //月ごとのリストのデータ
    val name: String,
    val moneyRecordList: List<MoneyRecord>
)

data class MoneyRecordUiState(
    val id: Int = 0,
    val time: Long = 0,
    val amount: Int = 0, //正の数
    val category: String = "その他",
    val memo: String = "",

    val sign: Int = -1,
    val input: String = ""
)

//オブジェクト試行的関数(以下略)
//MoneyRecordをMoneyRecordUiStateに変換する
fun MoneyRecord.toMoneyRecordUiState(): MoneyRecordUiState = MoneyRecordUiState(
    id = id,
    time = time,
    amount = if (amount > 0) amount else amount * -1,
    category = category,
    memo = memo,
    sign = if (amount > 0) 1 else -1,
    input = if (amount > 0) amount.toString() else (amount * -1).toString(),
)

//MoneyRecordUiStateをMoneyRecordに変換する
fun MoneyRecordUiState.toMoneyRecord(): MoneyRecord = MoneyRecord(
    id = id,
    time = time,
    amount = input.toInt() * sign,
    category = category,
    memo = memo
)

//MoneyRecordUiStateの入力が有効であるか返す
fun MoneyRecordUiState.isValid(): Boolean {
    val a = input.toIntOrNull() ?: return false

    if (a <= 0) return false
    if (memo.contains("_")) return false
    if (memo.contains("/")) return false

    return true
}

fun MoneyRecord.toOriString(): String {
    return "${id}_${time}_${amount}_${category}_${memo}"
}
fun String.toMoneyRecord(): MoneyRecord {
    val parts = this.split("_")
    return MoneyRecord(
        id = parts[0].toInt(),
        time = parts[1].toLong(),
        amount = parts[2].toInt(),
        category = parts[3],
        memo = parts[4],
    )
}

val moneyRecordGroupListForTest = listOf<MoneyRecordGroup>(
    MoneyRecordGroup(
        name = "2025年11月",
        moneyRecordList = listOf<MoneyRecord>(
            MoneyRecord(
                id = 5,
                time = 1762083602,
                amount = -2400,
                category = "食費",
                memo = "スーパー"
            ),
            MoneyRecord(
                id = 4,
                time = 1762083600,
                amount = 60000,
                category = "その他",
                memo = "バイト代"
            ),
            MoneyRecord(
                id = 3,
                time = 1761997204,
                amount = -1977,
                category = "家",
                memo = "電気代"
            ),
            MoneyRecord(
                id = 2,
                time = 1761997202,
                amount = -1000,
                category = "娯楽",
                memo = "カラオケ"
            ),
            MoneyRecord(
                id = 1,
                time = 1761997200,
                amount = -150,
                category = "食費",
                memo = "コンビニ"
            ),
        )
    ),
    MoneyRecordGroup(
        name = "2025年10月",
        moneyRecordList = listOf<MoneyRecord>(
            MoneyRecord(
                id = 0,
                time = 1761910801,
                amount = 100000,
                category = "その他",
                memo = "初期設定"
            )
        )
    )
)

//Dao ----------------------------------------------------------------------------------------------
@Dao
interface MoneyRecordDao {
    @Query("SELECT * from money_records ORDER BY time DESC, id DESC")
    fun getAllItems(): Flow<List<MoneyRecord>>

    @Query("SELECT * from money_records WHERE id = :id")
    fun getItem(id: Int): Flow<MoneyRecord>


    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
    suspend fun insert(item: MoneyRecord)

    @Update
    suspend fun update(item: MoneyRecord)

    @Delete
    suspend fun delete(item: MoneyRecord)

    @Query("DELETE FROM money_records WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM money_records")
    suspend fun deleteAllItems()
}

//Repository ---------------------------------------------------------------------------------------
interface MoneyRecordRepository {
    fun getAllItemsStream(): Flow<List<MoneyRecord>>

    fun getItemStream(id: Int): Flow<MoneyRecord?>

    suspend fun insertItem(item: MoneyRecord)

    suspend fun deleteItem(item: MoneyRecord)

    suspend fun updateItem(item: MoneyRecord)

    suspend fun deleteItemById(id: Int)

    suspend fun deleteAllItems()
}

class OfflineMoneyRecordsRepository(private val moneyRecordDao: MoneyRecordDao) :
    MoneyRecordRepository {
    override fun getAllItemsStream(): Flow<List<MoneyRecord>> = moneyRecordDao.getAllItems()

    override fun getItemStream(id: Int): Flow<MoneyRecord?> = moneyRecordDao.getItem(id)

    override suspend fun insertItem(item: MoneyRecord) = moneyRecordDao.insert(item)

    override suspend fun deleteItem(item: MoneyRecord) = moneyRecordDao.delete(item)

    override suspend fun updateItem(item: MoneyRecord) = moneyRecordDao.update(item)

    override suspend fun deleteItemById(id: Int) = moneyRecordDao.deleteById(id)

    override suspend fun deleteAllItems() = moneyRecordDao.deleteAllItems()
}

//Database -----------------------------------------------------------------------------------------
@Database(entities = [MoneyRecord::class], version = 1, exportSchema = false)
abstract class MoneyRecordDatabase : RoomDatabase() {

    abstract fun moneyRecordDao(): MoneyRecordDao

    companion object {
        @Volatile
        private var Instance: MoneyRecordDatabase? = null

        fun getDatabase(context: Context): MoneyRecordDatabase {
            return Instance ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MoneyRecordDatabase::class.java,
                    "database_money_record"
                ).build()
                Instance = instance
                instance
            }
        }
    }
}