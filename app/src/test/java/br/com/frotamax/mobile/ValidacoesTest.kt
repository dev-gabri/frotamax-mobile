package br.com.frotamax.mobile
import br.com.frotamax.mobile.domain.validation.Validacoes
import org.junit.Assert.*
import org.junit.Test
class ValidacoesTest {
 @Test fun identificadorObrigatorio() { assertNotNull(Validacoes.identificador("  ")); assertNull(Validacoes.identificador("motorista.demo")) }
 @Test fun quilometragemValida() { listOf("0", "12345", " 42 ").forEach { assertNull(Validacoes.quilometragem(it)) } }
 @Test fun quilometragemInvalida() { listOf("", "-1", "NaN", "1.5", "9999999999999999999999").forEach { assertNotNull(Validacoes.quilometragem(it)) } }
 @Test fun veiculoObrigatorio() { assertNotNull(Validacoes.veiculo(null)); assertNotNull(Validacoes.veiculo(0)); assertNull(Validacoes.veiculo(1)) }
 @Test fun pinValido() { listOf("1234", "123456").forEach { assertNull(Validacoes.pin(it)) } }
 @Test fun pinInvalido() { listOf("", "123", "1234567", "12a4", " 1234").forEach { assertNotNull(Validacoes.pin(it)) } }
 @Test fun pinNuncaEmTexto() { val h = br.com.frotamax.mobile.domain.security.Pin.resumo("s", "1234"); assertFalse(h.contains("1234")); assertTrue(br.com.frotamax.mobile.domain.security.Pin.confere("s", h, "1234")); assertFalse(br.com.frotamax.mobile.domain.security.Pin.confere("s", h, "1235")) }
 @Test fun campoObrigatorio() { assertNotNull(Validacoes.obrigatorio(" ")); assertNull(Validacoes.obrigatorio("Pneu")) }
}
