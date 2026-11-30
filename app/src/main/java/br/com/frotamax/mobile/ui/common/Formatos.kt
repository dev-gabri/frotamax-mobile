package br.com.frotamax.mobile.ui.common
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
object Formatos {
    private val local = Locale("pt", "BR")
    fun km(value: Long): String = NumberFormat.getIntegerInstance(local).format(value) + " km"
    fun dataHora(epochMs: Long): String = SimpleDateFormat("dd/MM/yyyy HH:mm", local).format(Date(epochMs))
}
