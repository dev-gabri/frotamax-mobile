package br.com.frotamax.mobile.ui

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import br.com.frotamax.mobile.databinding.ActivityMainBinding
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import androidx.core.widget.doAfterTextChanged

class MainActivity : AppCompatActivity() {
    private val model: FleetViewModel by viewModels()
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (model.screen.value) {
                    is Screen.Detail -> model.backToVehicles()
                    is Screen.Vehicles -> model.logout()
                    Screen.Loading -> Unit
                    else -> finish()
                }
            }
        })
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { model.screen.collect(::render) }
        }
    }
    private fun render(screen: Screen) {
        binding.actions.removeAllViews()
        binding.message.text = ""
        when (screen) {
            Screen.Loading -> { binding.title.text = "Aguarde"; binding.message.text = "Consultando armazenamento local…" }
            is Screen.Setup -> {
                binding.title.text = "Preparar demonstração"
                binding.message.text = screen.message.ifBlank { "Dados fictícios. Defina a senha local de teste para demo.operador." }
                val password = field("Senha de demonstração", true)
                button("Preparar") { model.setup(readPassword(password)) }
            }
            is Screen.Login -> {
                binding.title.text = "Acesso"
                binding.message.text = screen.message
                val login = field("Usuário")
                val password = field("Senha", true)
                button("Entrar") { model.login(login.text.toString(), readPassword(password)) }
            }
            is Screen.Vehicles -> {
                binding.title.text = "Selecionar veículo"
                binding.message.text = screen.message.ifBlank { if (screen.items.isEmpty()) "Não há veículos disponíveis." else "Selecione um veículo de demonstração." }
                val query = field("Buscar por placa ou modelo")
                val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                binding.actions.addView(results)
                fun showVehicles(text: String) {
                    results.removeAllViews()
                    val items = screen.items.filter { it.plate.contains(text, true) || it.model.contains(text, true) }
                    if (items.isEmpty()) results.addView(TextView(this).apply { this.text = "Nenhum veículo encontrado." })
                    items.forEach { v ->
                        results.addView(MaterialButton(this).apply {
                            this.text = "${v.plate} · ${v.model}"
                            minHeight = dp(48); isAllCaps = false
                            setOnClickListener { model.select(v.id) }
                        }, LinearLayout.LayoutParams(-1, -2))
                    }
                }
                showVehicles("")
                query.doAfterTextChanged { showVehicles(it.toString().trim()) }
                button("Sair") { model.logout() }
            }
            is Screen.Detail -> {
                binding.title.text = "Veículo selecionado"
                binding.message.text = "${screen.vehicle.plate}\n${screen.vehicle.model}\nIdentificação: ${screen.vehicle.identification}\nSituação: ativo"
                val note = TextView(this).apply { text = "Quilometragem, checklist e ocorrências serão adicionados nos próximos incrementos."; textSize = 16f }
                binding.actions.addView(note)
                button("Selecionar outro veículo") { model.backToVehicles() }
                button("Sair") { model.logout() }
            }
        }
    }
    private fun field(label: String, password: Boolean = false): EditText {
        val caption = TextView(this).apply { text = label; textSize = 16f }
        val edit = EditText(this).apply {
            id = View.generateViewId()
            isSingleLine = true
            inputType = if (password) InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD else InputType.TYPE_CLASS_TEXT
            isSaveEnabled = false
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
            minHeight = dp(48)
        }
        caption.labelFor = edit.id
        binding.actions.addView(caption)
        binding.actions.addView(edit, LinearLayout.LayoutParams(-1, -2))
        return edit
    }
    private fun readPassword(edit: EditText): CharArray = CharArray(edit.text.length) { edit.text[it] }.also { edit.text.clear() }
    private fun button(label: String, onClick: () -> Unit) {
        val button = MaterialButton(this).apply { text = label; minHeight = dp(48); isAllCaps = false; setOnClickListener { onClick() } }
        binding.actions.addView(button, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
