package br.com.frotamax.mobile.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FleetRepositoryTest {
    @Test fun localDemoRejectsInvalidUsersAndVehicles() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), FleetDatabase::class.java).build()
        try {
            val repo = FleetRepository(db)
            val password = CharArray(12) { ('a'.code + it).toChar() }
            repo.prepareDemo(password)
            assertFalse(repo.needsSetup())
            assertNull(repo.authenticate("demo.inativo", password))
            assertNull(repo.authenticate("demo.operador", CharArray(12) { 'x' }))
            val user = requireNotNull(repo.authenticate("demo.operador", password))
            assertEquals(2, repo.vehicles(user).size)
            assertNull(repo.selectVehicle(user, 3))
            assertEquals("DEMO-001", repo.selectVehicle(user, 1)?.plate)
        } finally { db.close() }
    }
}
