package br.com.frotamax.mobile.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users", indices = [Index(value = ["login"], unique = true)])
data class UserEntity(
    @PrimaryKey val id: Long, val name: String, val login: String, val profile: String,
    val active: Boolean, val passwordSalt: ByteArray, val passwordHash: ByteArray
)

@Entity(tableName = "vehicles", indices = [Index(value = ["plate"], unique = true)])
data class VehicleEntity(
    @PrimaryKey val id: Long, val plate: String, val model: String,
    val identification: String, val active: Boolean
)
