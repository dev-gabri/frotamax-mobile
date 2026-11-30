package br.com.frotamax.mobile.data.repository
import androidx.room.withTransaction
import br.com.frotamax.mobile.data.local.database.FrotaDatabase
import br.com.frotamax.mobile.data.local.entity.*
import br.com.frotamax.mobile.domain.model.Autenticacao
class FrotaRepository(private val db: FrotaDatabase) : Autenticacao {
    val veiculos = db.frotaDao().veiculos()
    suspend fun prepararDemonstracao() = db.withTransaction {
        db.frotaDao().inserirUsuarios(listOf(Usuario(1, "Carlos (demonstração)", "motorista.demo", "Motorista", "Ativo")))
        db.frotaDao().inserirVeiculos(listOf(
            Veiculo(1, "ABC-1D23", "Fiat Strada 2023", "Veículo 01", "Disponível"),
            Veiculo(2, "DEF-5G67", "VW Saveiro 2022", "Veículo 02", "Disponível"),
            Veiculo(3, "GHI-9J01", "Chevrolet Onix 2021", "Veículo 03", "Em uso"),
            Veiculo(4, "JKL-3M45", "Ford Ranger 2020", "Veículo 04", "Manutenção")
        ))
    }
    override suspend fun entrar(identifier: String): Usuario? = db.frotaDao().usuario(identifier.trim())
    suspend fun veiculo(id: Long) = db.frotaDao().veiculo(id)
}
