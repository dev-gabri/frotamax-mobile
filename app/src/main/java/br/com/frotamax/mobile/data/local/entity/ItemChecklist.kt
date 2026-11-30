package br.com.frotamax.mobile.data.local.entity
import androidx.room.*
@Entity(foreignKeys = [ForeignKey(entity = Checklist::class, parentColumns = ["id"], childColumns = ["checklistId"], onDelete = ForeignKey.CASCADE)], indices = [Index("checklistId")])
data class ItemChecklist(@PrimaryKey(autoGenerate = true) val id: Long = 0, val checklistId: Long, val itemVerificado: String, val condicao: String, val observacao: String)
