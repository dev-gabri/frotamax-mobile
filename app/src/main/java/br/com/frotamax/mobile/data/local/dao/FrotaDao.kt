package br.com.frotamax.mobile.data.local.dao
import androidx.room.*
import br.com.frotamax.mobile.data.local.entity.*
import kotlinx.coroutines.flow.Flow
@Dao
interface FrotaDao {
    @Query("SELECT * FROM Usuario WHERE identificadorAcesso = :identifier AND situacao = 'Ativo' LIMIT 1")
    suspend fun usuario(identifier: String): Usuario?
    @Query("SELECT * FROM Veiculo ORDER BY placa") fun veiculos(): Flow<List<Veiculo>>
    @Query("SELECT * FROM Veiculo WHERE id = :id") suspend fun veiculo(id: Long): Veiculo?
    @Query("SELECT * FROM Usuario") suspend fun usuarios(): List<Usuario>
    @Query("SELECT * FROM Veiculo") suspend fun listaVeiculos(): List<Veiculo>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun inserirUsuarios(values: List<Usuario>)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun inserirVeiculos(values: List<Veiculo>)
}
