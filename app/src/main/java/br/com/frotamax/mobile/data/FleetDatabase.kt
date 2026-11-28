package br.com.frotamax.mobile.data

import android.content.Context
import androidx.room.*

@Dao
interface UserDao {
    @Query("SELECT COUNT(*) FROM users") suspend fun count(): Int
    @Query("SELECT * FROM users WHERE login = :login LIMIT 1") suspend fun find(login: String): UserEntity?
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1") suspend fun findById(id: Long): UserEntity?
    @Insert suspend fun insertAll(users: List<UserEntity>)
}

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles WHERE active = 1 ORDER BY plate") suspend fun activeVehicles(): List<VehicleEntity>
    @Query("SELECT * FROM vehicles WHERE id = :id AND active = 1 LIMIT 1") suspend fun findActive(id: Long): VehicleEntity?
    @Insert suspend fun insertAll(vehicles: List<VehicleEntity>)
}

@Database(entities = [UserEntity::class, VehicleEntity::class], version = 1, exportSchema = true)
abstract class FleetDatabase : RoomDatabase() {
    abstract fun users(): UserDao
    abstract fun vehicles(): VehicleDao
    companion object {
        @Volatile private var instance: FleetDatabase? = null
        fun get(context: Context): FleetDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext,
                FleetDatabase::class.java, "frotamax-local.db").build().also { instance = it }
        }
    }
}
