package br.com.frotamax.mobile.data.local.entity
import androidx.room.*
@Entity(indices = [Index(value = ["placa"], unique = true)])
data class Veiculo(@PrimaryKey(autoGenerate = true) val id: Long = 0, val placa: String, val modelo: String, val identificacao: String, val situacao: String)
