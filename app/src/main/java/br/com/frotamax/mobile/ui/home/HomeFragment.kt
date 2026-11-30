package br.com.frotamax.mobile.ui.home
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.*
import br.com.frotamax.mobile.R
import br.com.frotamax.mobile.databinding.FragmentHomeBinding
import br.com.frotamax.mobile.ui.*
import kotlinx.coroutines.launch
class HomeFragment : Fragment(R.layout.fragment_home) {
    private val model: FrotaViewModel by activityViewModels()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentHomeBinding.bind(view)
        binding.choose.setOnClickListener { (requireActivity() as MainActivity).mostrarVeiculos() }
        binding.logout.setOnClickListener { model.sair() }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.sessao.collect { state ->
                    binding.welcome.text = getString(R.string.welcome, state.usuario?.nome.orEmpty())
                    binding.vehicleTitle.text = state.veiculo?.placa ?: getString(R.string.no_vehicle)
                    binding.vehicleInfo.text = state.veiculo?.let { "${it.modelo}\n${it.identificacao} • ${it.situacao}" } ?: getString(R.string.no_vehicle_help)
                    binding.choose.setText(if (state.veiculo == null) R.string.choose else R.string.change)
                }
            }
        }
    }
}
