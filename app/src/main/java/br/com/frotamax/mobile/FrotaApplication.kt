package br.com.frotamax.mobile
import android.app.Application
import androidx.room.Room
import br.com.frotamax.mobile.data.local.database.FrotaDatabase
import br.com.frotamax.mobile.data.repository.FrotaRepository
class FrotaApplication : Application() {
    val repository by lazy {
        FrotaRepository(Room.databaseBuilder(this, FrotaDatabase::class.java, "frotamax-demo.db").build())
    }
}
