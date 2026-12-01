package br.com.frotamax.mobile.data.repository
import androidx.room.withTransaction
import br.com.frotamax.mobile.data.local.database.FrotaDatabase
import br.com.frotamax.mobile.data.local.entity.*
import br.com.frotamax.mobile.domain.export.ExportadorCsv
import br.com.frotamax.mobile.domain.model.Autenticacao
import br.com.frotamax.mobile.domain.security.Pin
class FrotaRepository(private val db: FrotaDatabase) : Autenticacao {
    val veiculos = db.frotaDao().veiculos()
    /** Prepara usuários e veículos fictícios. Idempotente: não duplica registros. */
    suspend fun prepararDemonstracao() = db.withTransaction {
        db.frotaDao().inserirUsuarios(listOf(
            usuario(1, "Carlos (demonstração)", "motorista.demo", "Motorista", "Ativo", "1234"),
            usuario(2, "Ana (demonstração)", "colaborador.demo", "Colaborador", "Ativo", "4321"),
            usuario(3, "Usuário inativo (demonstração)", "inativo.demo", "Motorista", "Inativo", "1111")
        ))
        db.frotaDao().inserirVeiculos(listOf(
            Veiculo(1, "ABC1D23", "Toyota Corolla 2023", "FM-001 • Unidade Matriz", "Disponível", 62_350),
            Veiculo(2, "QWE3R45", "Volkswagen T-Cross 2024", "FM-003 • Unidade Comercial", "Disponível", 38_920),
            Veiculo(3, "ASD6F78", "Nissan Frontier 2022", "FM-006 • Unidade Operacional", "Disponível", 72_430),
            Veiculo(4, "ZXC8V90", "Hyundai HB20 2024", "FM-008 • Unidade Comercial", "Disponível", 8_740),
            Veiculo(5, "GHJ7K89", "Fiat Fiorino 2020", "FM-007 • Unidade Matriz", "Indisponível", 98_110)
        ))
    }
    private fun usuario(id: Long, nome: String, login: String, perfil: String, situacao: String, pin: String): Usuario {
        val sal = "frotamax-demo-$id"
        return Usuario(id, nome, login, perfil, situacao, sal, Pin.resumo(sal, pin))
    }
    override suspend fun entrar(identifier: String, pin: String): Usuario? =
        db.frotaDao().usuario(identifier.trim().lowercase())?.takeIf { Pin.confere(it.pinSal, it.pinHash, pin) }
    suspend fun veiculo(id: Long) = db.frotaDao().veiculo(id)

    /** Última quilometragem conhecida: maior valor entre o cadastro do veículo e os registros já feitos. */
    suspend fun referenciaQuilometragem(veiculoId: Long): Long {
        val cadastro = db.frotaDao().veiculo(veiculoId)?.quilometragemCadastrada ?: 0
        return maxOf(cadastro, db.operacaoDao().maiorQuilometragem(veiculoId) ?: 0)
    }
    suspend fun registrarQuilometragem(usuarioId: Long, veiculoId: Long, km: Long, agora: Long): Long =
        db.operacaoDao().inserirQuilometragem(RegistroQuilometragem(usuarioId = usuarioId, veiculoId = veiculoId, quilometragem = km, dataHora = agora))
    suspend fun salvarChecklist(usuarioId: Long, veiculoId: Long, agora: Long, situacao: String, observacaoGeral: String, itens: List<ItemChecklist>): Long =
        db.operacaoDao().salvarChecklist(Checklist(usuarioId = usuarioId, veiculoId = veiculoId, dataHora = agora, situacao = situacao, observacaoGeral = observacaoGeral), itens)
    suspend fun registrarOcorrencia(usuarioId: Long, veiculoId: Long, tipo: String, descricao: String, agora: Long): Long =
        db.operacaoDao().inserirOcorrencia(Ocorrencia(usuarioId = usuarioId, veiculoId = veiculoId, tipo = tipo, descricao = descricao, dataHora = agora))

    /** Histórico do veículo: registros mais recentes primeiro. */
    suspend fun historico(veiculoId: Long): List<RegistroHistorico> {
        val dao = db.operacaoDao()
        val nomes = db.frotaDao().usuarios().associate { it.id to it.nome }
        val lista = mutableListOf<RegistroHistorico>()
        dao.quilometragens(veiculoId).forEach { lista += RegistroHistorico(it.dataHora, "Quilometragem", String.format(java.util.Locale("pt", "BR"), "%,d km", it.quilometragem), nomes[it.usuarioId].orEmpty()) }
        dao.checklists(veiculoId).forEach { c ->
            val pendentes = dao.itens(c.id).filter { it.condicao != "OK" }
            val detalhe = if (pendentes.isEmpty()) c.situacao else c.situacao + ": " + pendentes.joinToString("; ") { "${it.itemVerificado} (${it.condicao}) — ${it.observacao}" }
            lista += RegistroHistorico(c.dataHora, "Checklist", detalhe, nomes[c.usuarioId].orEmpty())
        }
        dao.ocorrencias(veiculoId).forEach { lista += RegistroHistorico(it.dataHora, "Ocorrência • ${it.tipo}", it.descricao, nomes[it.usuarioId].orEmpty()) }
        return lista.sortedByDescending { it.dataHora }
    }
    suspend fun exportarCsv(): String {
        val dao = db.operacaoDao()
        return ExportadorCsv.gerar(db.frotaDao().usuarios(), db.frotaDao().listaVeiculos(), dao.todasQuilometragens(), dao.todosChecklists(), dao.todosItens(), dao.todasOcorrencias())
    }
}
data class RegistroHistorico(val dataHora: Long, val tipo: String, val detalhe: String, val usuario: String)
