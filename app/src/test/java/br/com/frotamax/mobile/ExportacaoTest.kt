package br.com.frotamax.mobile
import br.com.frotamax.mobile.data.local.entity.*
import br.com.frotamax.mobile.domain.export.ExportadorCsv
import br.com.frotamax.mobile.domain.rules.RegraOcorrencia
import org.junit.Assert.*
import org.junit.Test
import java.util.TimeZone
class ExportacaoTest {
    private val utc = TimeZone.getTimeZone("UTC")
    private val u = listOf(Usuario(1, "Carlos (demonstração)", "motorista.demo", "Motorista", "Ativo", "s", "h"))
    private val v = listOf(Veiculo(1, "ABC1D23", "Toyota Corolla 2023", "FM-001", "Disponível", 62_350))
    @Test fun csvTemCabecalhoBomELinhasOrdenadas() {
        val csv = ExportadorCsv.gerar(u, v,
            listOf(RegistroQuilometragem(1, 1, 1, 62_500, 2_000)),
            listOf(Checklist(7, 1, 1, 1_000, "Com pendências", "")),
            listOf(ItemChecklist(1, 7, "Pneus e estepe", "Problema", "Furado")),
            listOf(Ocorrencia(1, 1, 1, "Pneu", "Pneu furado na rodovia", 3_000)), utc)
        assertTrue(csv.startsWith(ExportadorCsv.BOM + "registro;data_hora;placa"))
        val linhas = csv.removePrefix(ExportadorCsv.BOM + "").trim().split("\r\n")
        assertEquals(5, linhas.size)
        assertTrue(linhas[1].startsWith("Checklist;01/01/1970 00:00;ABC1D23"))
        assertTrue(linhas[2].contains("Pneus e estepe;Problema;Furado"))
        assertTrue(linhas[3].startsWith("Quilometragem") && linhas[3].contains(";62500;"))
        assertTrue(linhas[4].startsWith("Ocorrência"))
        assertFalse(csv.contains("motorista.demo"))
    }
    @Test fun csvVazioTemSoCabecalho() {
        assertEquals(ExportadorCsv.BOM + "" + ExportadorCsv.CABECALHO.joinToString(";") + "\r\n", ExportadorCsv.gerar(u, v, emptyList(), emptyList(), emptyList(), emptyList(), utc))
    }
    @Test fun campoEscapaSeparadorAspasEFormula() {
        assertEquals("\"a;b\"", ExportadorCsv.campo("a;b"))
        assertEquals("\"diz \"\"oi\"\"\"", ExportadorCsv.campo("diz \"oi\""))
        assertEquals("'=SOMA(A1)", ExportadorCsv.campo("=SOMA(A1)"))
        assertEquals("62500", ExportadorCsv.campo("62500"))
    }
    @Test fun regrasDeOcorrencia() {
        assertNotNull(RegraOcorrencia.validarTipo(null)); assertNotNull(RegraOcorrencia.validarTipo("Inventado")); assertNull(RegraOcorrencia.validarTipo("Avaria"))
        assertNotNull(RegraOcorrencia.validarDescricao("curta")); assertNull(RegraOcorrencia.validarDescricao("Retrovisor quebrado"))
        assertNotNull(RegraOcorrencia.validarDescricao("x".repeat(501)))
    }
}
