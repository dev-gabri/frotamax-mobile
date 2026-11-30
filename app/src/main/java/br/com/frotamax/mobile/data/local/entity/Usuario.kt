package br.com.frotamax.mobile.data.local.entity
import androidx.room.*
/** Usuário autorizado. O PIN nunca é gravado em texto: apenas o resumo SHA-256 com sal próprio. */
@Entity(indices = [Index(value = ["identificadorAcesso"], unique = true)])
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val identificadorAcesso: String,
    val perfil: String,
    val situacao: String,
    val pinSal: String,
    val pinHash: String
)
