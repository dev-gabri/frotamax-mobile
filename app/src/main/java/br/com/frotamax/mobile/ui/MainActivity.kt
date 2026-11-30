package br.com.frotamax.mobile.ui
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.*
import androidx.lifecycle.*
import br.com.frotamax.mobile.R
import br.com.frotamax.mobile.ui.login.LoginFragment
import br.com.frotamax.mobile.ui.home.HomeFragment
import br.com.frotamax.mobile.ui.vehicle.VehicleFragment
import kotlinx.coroutines.launch
class MainActivity : AppCompatActivity(R.layout.activity_main) {
    private val model: FrotaViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, findViewById(R.id.root)).isAppearanceLightNavigationBars = true
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                model.sessao.collect { state ->
                    val current = supportFragmentManager.findFragmentById(R.id.content)
                    if (state.usuario == null && current !is LoginFragment) {
                        supportFragmentManager.popBackStackImmediate(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
                        supportFragmentManager.beginTransaction().replace(R.id.content, LoginFragment()).commit()
                    } else if (state.usuario != null && (current == null || current is LoginFragment)) {
                        supportFragmentManager.beginTransaction().replace(R.id.content, HomeFragment()).commit()
                    }
                }
            }
        }
    }
    fun mostrarVeiculos() = abrir(VehicleFragment(), "veiculos")
    /** Abre uma tela de operação sobre o início; o botão voltar retorna ao início. */
    fun abrir(fragment: androidx.fragment.app.Fragment, nome: String) {
        supportFragmentManager.beginTransaction().replace(R.id.content, fragment).addToBackStack(nome).commit()
    }
}
