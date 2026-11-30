package br.com.frotamax.mobile.data.local.entity
import androidx.room.*
@Entity(foreignKeys = [
    ForeignKey(entity = Usuario::class, parentColumns = ["id"], childColumns = ["usuarioId"], onDelete = ForeignKey.RESTRICT),
    ForeignKey(entity = Veiculo::class, parentColumns = ["id"], childColumns = ["veiculoId"], onDelete = ForeignKey.RESTRICT)
], indices = [Index("usuarioId"), Index("veiculoId")])
data class RegistroQuilometragem(@PrimaryKey(autoGenerate = true) val id: Long = 0, val usuarioId: Long, val veiculoId: Long, val quilometragem: Long, val dataHora: Long)
