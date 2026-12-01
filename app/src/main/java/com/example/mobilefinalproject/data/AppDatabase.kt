package com.example.mobilefinalproject.data

import android.content.Context
import androidx.room.*
import com.example.mobilefinalproject.shell.AppSession
import kotlinx.coroutines.flow.Flow
import java.io.File

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val weight: Float?,
    val calories: Int?
)

@Dao
interface WeightLogDao {
    @Query("SELECT * FROM weight_logs ORDER BY id")
    fun getAllLogs(): Flow<List<WeightLogEntity>>

    @Insert
    suspend fun insertLog(log: WeightLogEntity)

    @Query("DELETE FROM weight_logs WHERE id = (SELECT MAX(id) FROM weight_logs)")
    suspend fun deleteLastLog(): Int
}

@Database(entities = [WeightLogEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun weightLogDao(): WeightLogDao

    companion object {
        private val instances = mutableMapOf<String, AppDatabase>()

        @Synchronized
        fun getDatabase(context: Context): AppDatabase {
            val account = checkNotNull(AppSession.account) { "Sign in before opening weight logs" }
            val path = File(context.noBackupFilesDir, "weight_${account.id}.db").absolutePath
            return instances.getOrPut(path) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, path).build()
            }
        }
    }
}
