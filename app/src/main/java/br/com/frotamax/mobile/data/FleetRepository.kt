package br.com.frotamax.mobile.data

import androidx.room.withTransaction
import br.com.frotamax.mobile.BuildConfig
import br.com.frotamax.mobile.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class SessionUser(val id: Long, val name: String)

class FleetRepository(private val db: FleetDatabase, private val hasher: PasswordHasher = PasswordHasher()) {
    suspend fun needsSetup(): Boolean = BuildConfig.DEBUG && db.users().count() == 0

    /** Debug-only, local, fictitious data. The operator chooses a password at setup. */
    suspend fun prepareDemo(password: CharArray) = withContext(Dispatchers.IO) {
        check(BuildConfig.DEBUG)
        require(password.size in 8..128)
        val verifier = hasher.create(password)
        val disabled = hasher.create(password)
        db.withTransaction {
            check(db.users().count() == 0)
            db.users().insertAll(listOf(
                UserEntity(1, "Operador de demonstração", "demo.operador", "MOTORISTA", true, verifier.salt, verifier.hash),
                UserEntity(2, "Conta inativa fictícia", "demo.inativo", "MOTORISTA", false, disabled.salt, disabled.hash)
            ))
            db.vehicles().insertAll(listOf(
                VehicleEntity(1, "DEMO-001", "Utilitário A", "FROTA-01", true),
                VehicleEntity(2, "DEMO-002", "Utilitário B", "FROTA-02", true),
                VehicleEntity(3, "DEMO-003", "Veículo inativo", "FROTA-03", false)
            ))
        }
    }

    suspend fun authenticate(login: String, password: CharArray): SessionUser? = withContext(Dispatchers.IO) {
        if (login.isBlank() || login.length > 100 || password.isEmpty() || password.size > 128) return@withContext null
        val user = db.users().find(login.trim().lowercase(Locale.ROOT)) ?: return@withContext null
        if (!user.active || !hasher.matches(password, user.passwordSalt, user.passwordHash)) return@withContext null
        SessionUser(user.id, user.name)
    }
    private suspend fun authorize(session: SessionUser) {
        check(db.users().findById(session.id)?.active == true)
    }
    suspend fun vehicles(session: SessionUser): List<VehicleEntity> {
        authorize(session)
        return db.vehicles().activeVehicles()
    }
    suspend fun selectVehicle(session: SessionUser, id: Long): VehicleEntity? {
        authorize(session)
        return db.vehicles().findActive(id)
    }
}
