package br.com.frotamax.mobile.data.local.entity
import androidx.room.*
@Entity(indices = [Index(value = ["identificadorAcesso"], unique = true)])
data class Usuario(@PrimaryKey(autoGenerate = true) val id: Long = 0, val nome: String, val identificadorAcesso: String, val perfil: String, val situacao: String)
