package br.com.frotamax.mobile.domain.model
import br.com.frotamax.mobile.data.local.entity.Usuario
/** Contrato de acesso. A implementação atual é local e fictícia; pode ser trocada por autenticação corporativa. */
interface Autenticacao { suspend fun entrar(identifier: String, pin: String): Usuario? }
