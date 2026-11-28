package br.com.frotamax.mobile.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.frotamax.mobile.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Loading : Screen
    data class Setup(val message: String = "") : Screen
    data class Login(val message: String = "") : Screen
    data class Vehicles(val items: List<VehicleEntity>, val message: String = "") : Screen
    data class Detail(val vehicle: VehicleEntity) : Screen
}

class FleetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FleetRepository(FleetDatabase.get(application))
    private val mutableScreen = MutableStateFlow<Screen>(Screen.Loading)
    val screen = mutableScreen.asStateFlow()
    private var session: SessionUser? = null
    init { initialize() }

    private fun execute(onError: () -> Unit, action: suspend () -> Unit) {
        if (mutableScreen.value == Screen.Loading && session != null) return
        mutableScreen.value = Screen.Loading
        viewModelScope.launch {
            try { action() } catch (e: CancellationException) { throw e }
            catch (_: Exception) { onError() }
        }
    }
    private fun initialize() = execute({ mutableScreen.value = Screen.Login("Não foi possível abrir os dados locais.") }) {
        mutableScreen.value = if (repository.needsSetup()) Screen.Setup() else Screen.Login()
    }
    fun setup(password: CharArray) {
        if (mutableScreen.value !is Screen.Setup) { password.fill('\u0000'); return }
        if (password.size !in 8..128) {
            password.fill('\u0000')
            mutableScreen.value = Screen.Setup("Escolha entre 8 e 128 caracteres.")
            return
        }
        execute({ mutableScreen.value = Screen.Setup("Não foi possível preparar a demonstração.") }) {
            try { repository.prepareDemo(password); mutableScreen.value = Screen.Login("Demonstração preparada. Use demo.operador.") }
            finally { password.fill('\u0000') }
        }
    }
    fun login(login: String, password: CharArray) {
        if (mutableScreen.value !is Screen.Login) { password.fill('\u0000'); return }
        execute({ session = null; mutableScreen.value = Screen.Login("Não foi possível acessar os dados locais.") }) {
            try {
                session = repository.authenticate(login, password)
                val user = session
                mutableScreen.value = if (user == null) Screen.Login("Acesso não autorizado. Confira os dados.")
                else Screen.Vehicles(repository.vehicles(user))
            } finally { password.fill('\u0000') }
        }
    }
    fun select(id: Long) {
        val user = session ?: return logout()
        if (mutableScreen.value !is Screen.Vehicles) return
        execute({ logoutWithError() }) {
            val vehicle = repository.selectVehicle(user, id)
            mutableScreen.value = if (vehicle == null) Screen.Vehicles(repository.vehicles(user), "Veículo indisponível.")
            else Screen.Detail(vehicle)
        }
    }
    fun backToVehicles() {
        val user = session ?: return logout()
        if (mutableScreen.value !is Screen.Detail) return
        execute({ logoutWithError() }) { mutableScreen.value = Screen.Vehicles(repository.vehicles(user)) }
    }
    fun logout() {
        session = null
        mutableScreen.value = Screen.Login()
    }
    private fun logoutWithError() {
        session = null
        mutableScreen.value = Screen.Login("Operação não concluída. Entre novamente.")
    }
}
