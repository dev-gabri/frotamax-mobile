package br.com.frotamax.mobile.data.local.dao
import androidx.room.*
import br.com.frotamax.mobile.data.local.entity.*
@Dao
abstract class OperacaoDao {
    @Insert abstract suspend fun inserirQuilometragem(value: RegistroQuilometragem): Long
    @Insert abstract suspend fun inserirOcorrencia(value: Ocorrencia): Long
    @Insert abstract suspend fun inserirChecklist(value: Checklist): Long
    @Insert abstract suspend fun inserirItens(values: List<ItemChecklist>)
    @Transaction open suspend fun salvarChecklist(value: Checklist, itens: List<ItemChecklist>): Long {
        val id = inserirChecklist(value)
        inserirItens(itens.map { it.copy(id = 0, checklistId = id) })
        return id
    }
    @Query("SELECT * FROM RegistroQuilometragem WHERE veiculoId = :id ORDER BY dataHora DESC")
    abstract suspend fun quilometragens(id: Long): List<RegistroQuilometragem>
    @Query("SELECT MAX(quilometragem) FROM RegistroQuilometragem WHERE veiculoId = :id")
    abstract suspend fun maiorQuilometragem(id: Long): Long?
    @Query("SELECT * FROM Checklist WHERE veiculoId = :id ORDER BY dataHora DESC")
    abstract suspend fun checklists(id: Long): List<Checklist>
    @Query("SELECT * FROM ItemChecklist WHERE checklistId = :id")
    abstract suspend fun itens(id: Long): List<ItemChecklist>
    @Query("SELECT * FROM Ocorrencia WHERE veiculoId = :id ORDER BY dataHora DESC")
    abstract suspend fun ocorrencias(id: Long): List<Ocorrencia>
    @Query("SELECT * FROM RegistroQuilometragem ORDER BY dataHora") abstract suspend fun todasQuilometragens(): List<RegistroQuilometragem>
    @Query("SELECT * FROM Checklist ORDER BY dataHora") abstract suspend fun todosChecklists(): List<Checklist>
    @Query("SELECT * FROM ItemChecklist ORDER BY checklistId, id") abstract suspend fun todosItens(): List<ItemChecklist>
    @Query("SELECT * FROM Ocorrencia ORDER BY dataHora") abstract suspend fun todasOcorrencias(): List<Ocorrencia>
}
