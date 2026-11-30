package br.com.frotamax.mobile.data.local.database
import androidx.room.*
import br.com.frotamax.mobile.data.local.dao.*
import br.com.frotamax.mobile.data.local.entity.*
@Database(entities = [Usuario::class, Veiculo::class, RegistroQuilometragem::class, Checklist::class, ItemChecklist::class, Ocorrencia::class], version = 1, exportSchema = true)
abstract class FrotaDatabase : RoomDatabase() {
    abstract fun frotaDao(): FrotaDao
    abstract fun operacaoDao(): OperacaoDao
}
