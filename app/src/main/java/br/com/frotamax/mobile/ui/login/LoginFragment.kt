package br.com.frotamax.mobile.ui.login
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.*
import br.com.frotamax.mobile.R
import br.com.frotamax.mobile.databinding.FragmentLoginBinding
import br.com.frotamax.mobile.ui.FrotaViewModel
import kotlinx.coroutines.launch
class LoginFragment : Fragment(R.layout.fragment_login) {
    private val model: FrotaViewModel by activityViewModels()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentLoginBinding.bind(view)
        fun entrar() = model.entrar(binding.identifier.text.toString(), binding.pin.text.toString())
        binding.enter.setOnClickListener { entrar() }
        binding.pin.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) { entrar(); true } else false
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.sessao.collect {
                    binding.progress.isVisible = it.carregando
                    binding.enter.isEnabled = !it.carregando
                    binding.pinLayout.error = it.erro
                    if (it.usuario == null && it.erro != null) binding.pin.setText("")
                }
            }
        }
    }
}
