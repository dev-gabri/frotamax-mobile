package br.com.frotamax.mobile
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import br.com.frotamax.mobile.data.local.database.FrotaDatabase
import br.com.frotamax.mobile.data.local.entity.*
import br.com.frotamax.mobile.data.repository.FrotaRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class FrotaDatabaseTest {
 private lateinit var db: FrotaDatabase
 @Before fun setup() { db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), FrotaDatabase::class.java).allowMainThreadQueries().build() }
 @After fun close() { db.close() }
 @Test fun demonstracaoIdempotenteELogin() = runTest {
  val repository = FrotaRepository(db)
  repository.prepararDemonstracao(); repository.prepararDemonstracao()
  assertEquals(5, repository.veiculos.first().size)
  assertNotNull(repository.entrar(" Motorista.Demo ", "1234"))
  assertNull(repository.entrar("motorista.demo", "9999"))
  assertNull(repository.entrar("inativo.demo", "1111"))
  assertNull(repository.entrar("inexistente", "1234"))
  assertEquals("ABC1D23", repository.veiculo(1)?.placa)
  assertTrue(db.frotaDao().usuario("motorista.demo")!!.pinHash.length == 64)
 }
 @Test fun checklistComItensERegistrosRelacionados() = runTest {
  FrotaRepository(db).prepararDemonstracao()
  val dao = db.operacaoDao()
  val id = dao.salvarChecklist(Checklist(usuarioId=1, veiculoId=1, dataHora=1, situacao="Concluído", observacaoGeral=""), listOf(ItemChecklist(checklistId=0, itemVerificado="Pneus", condicao="OK", observacao="")))
  assertEquals(id, dao.itens(id).single().checklistId)
  dao.inserirQuilometragem(RegistroQuilometragem(usuarioId=1, veiculoId=1, quilometragem=100, dataHora=1))
  dao.inserirOcorrencia(Ocorrencia(usuarioId=1, veiculoId=1, tipo="Outros", descricao="Teste", dataHora=1))
  assertEquals(100L, dao.quilometragens(1).single().quilometragem)
  assertEquals(1, dao.ocorrencias(1).size)
 }
 @Test fun referenciaDeQuilometragemUsaCadastroERegistros() = runTest {
  val repository = FrotaRepository(db); repository.prepararDemonstracao()
  assertEquals(62_350L, repository.referenciaQuilometragem(1))
  repository.registrarQuilometragem(1, 1, 62_500, 10)
  assertEquals(62_500L, repository.referenciaQuilometragem(1))
  assertEquals(38_920L, repository.referenciaQuilometragem(2))
 }
 @Test fun historicoReuneRegistrosDoVeiculo() = runTest {
  val repository = FrotaRepository(db); repository.prepararDemonstracao()
  repository.registrarQuilometragem(1, 1, 62_400, 100)
  repository.salvarChecklist(1, 1, 200, "Com pendências", "", listOf(ItemChecklist(checklistId = 0, itemVerificado = "Freios", condicao = "Atenção", observacao = "Ruído")))
  repository.registrarOcorrencia(1, 1, "Avaria", "Retrovisor quebrado", 300)
  repository.registrarOcorrencia(1, 2, "Pneu", "Outro veículo", 400)
  val h = repository.historico(1)
  assertEquals(listOf(300L, 200L, 100L), h.map { it.dataHora })
  assertTrue(h[1].detalhe.contains("Freios (Atenção) — Ruído"))
  assertEquals("Carlos (demonstração)", h[0].usuario)
  assertEquals(5, repository.exportarCsv().trim().split("\r\n").size - 1)
 }
 @Test fun rejeitaVeiculoInexistente() = runTest {
  FrotaRepository(db).prepararDemonstracao()
  try { db.operacaoDao().inserirQuilometragem(RegistroQuilometragem(usuarioId=1, veiculoId=999, quilometragem=0, dataHora=1)); fail("FK deveria rejeitar o registro") }
  catch (expected: android.database.sqlite.SQLiteConstraintException) { }
 }
}
