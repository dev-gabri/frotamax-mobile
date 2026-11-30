package br.com.frotamax.mobile.domain.model
import br.com.frotamax.mobile.data.local.entity.Usuario
interface Autenticacao { suspend fun entrar(identifier: String): Usuario? }
