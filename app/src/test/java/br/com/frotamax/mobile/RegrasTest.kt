package br.com.frotamax.mobile
import br.com.frotamax.mobile.domain.rules.RegraChecklist
import br.com.frotamax.mobile.domain.rules.RegraChecklist.Resposta
import br.com.frotamax.mobile.domain.rules.RegraQuilometragem
import br.com.frotamax.mobile.domain.rules.RegraQuilometragem.Resultado
import org.junit.Assert.*
import org.junit.Test
class RegrasTest {
    @Test fun kmMenorQueReferenciaEhRejeitado() { assertTrue(RegraQuilometragem.avaliar(62_349, 62_350) is Resultado.Invalida) }
    @Test fun kmIgualOuMaiorEhAceito() {
        assertEquals(Resultado.Valida, RegraQuilometragem.avaliar(62_350, 62_350))
        assertEquals(Resultado.Valida, RegraQuilometragem.avaliar(63_350, 62_350))
    }
    @Test fun saltoGrandePedeConfirmacao() { assertEquals(Resultado.ConfirmarSalto(1_001), RegraQuilometragem.avaliar(63_351, 62_350)) }
    private fun todos(condicao: String?, obs: String = "") = RegraChecklist.ITENS.map { Resposta(it, condicao, obs) }
    @Test fun checklistExigeTodosOsItens() {
        assertEquals(RegraChecklist.ITENS.size, RegraChecklist.validar(todos(null)).size)
        val parcial = todos(RegraChecklist.OK).toMutableList().also { it[2] = Resposta(it[2].item, null, "") }
        assertEquals(setOf(RegraChecklist.ITENS[2]), RegraChecklist.validar(parcial).keys)
    }
    @Test fun atencaoOuProblemaExigemObservacao() {
        assertEquals(RegraChecklist.ITENS.size, RegraChecklist.validar(todos(RegraChecklist.PROBLEMA)).size)
        assertTrue(RegraChecklist.validar(todos(RegraChecklist.ATENCAO, "Pneu traseiro gasto")).isEmpty())
    }
    @Test fun situacaoDoChecklist() {
        assertEquals(RegraChecklist.SEM_PENDENCIAS, RegraChecklist.situacao(todos(RegraChecklist.OK)))
        val umProblema = todos(RegraChecklist.OK).toMutableList().also { it[0] = Resposta(it[0].item, RegraChecklist.PROBLEMA, "Furado") }
        assertEquals(RegraChecklist.COM_PENDENCIAS, RegraChecklist.situacao(umProblema))
    }
}
