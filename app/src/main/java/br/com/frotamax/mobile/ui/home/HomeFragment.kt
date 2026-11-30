package br.com.frotamax.mobile.ui.home
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.*
import br.com.frotamax.mobile.R
import br.com.frotamax.mobile.databinding.FragmentHomeBinding
import br.com.frotamax.mobile.ui.*
import br.com.frotamax.mobile.ui.common.Formatos
import br.com.frotamax.mobile.ui.checklist.ChecklistFragment
import br.com.frotamax.mobile.ui.mileage.MileageFragment
import br.com.frotamax.mobile.ui.occurrence.OccurrenceFragment
import br.com.frotamax.mobile.ui.history.HistoryFragment
import androidx.core.view.isVisible
import kotlinx.coroutines.launch
class HomeFragment : Fragment(R.layout.fragment_home) {
    private val model: FrotaViewModel by activityViewModels()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentHomeBinding.bind(view)
        binding.choose.setOnClickListener { (requireActivity() as MainActivity).mostrarVeiculos() }
        binding.logout.setOnClickListener { model.sair() }
        val activity = requireActivity() as MainActivity
        binding.mileage.setOnClickListener { activity.abrir(MileageFragment(), "quilometragem") }
        binding.checklist.setOnClickListener { activity.abrir(ChecklistFragment(), "checklist") }
        binding.occurrence.setOnClickListener { activity.abrir(OccurrenceFragment(), "ocorrencia") }
        binding.history.setOnClickListener { activity.abrir(HistoryFragment(), "historico") }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.sessao.collect { state ->
                    binding.welcome.text = getString(R.string.welcome, state.usuario?.nome.orEmpty())
                    binding.vehicleTitle.text = state.veiculo?.placa ?: getString(R.string.no_vehicle)
                    binding.vehicleInfo.text = state.veiculo?.let { getString(R.string.vehicle_home, it.modelo, it.identificacao, it.situacao, Formatos.km(it.quilometragemCadastrada)) } ?: getString(R.string.no_vehicle_help)
                    binding.choose.setText(if (state.veiculo == null) R.string.choose else R.string.change)
                    val temVeiculo = state.veiculo != null
                    binding.operations.isVisible = temVeiculo
                    binding.operationsHint.isVisible = !temVeiculo
                }
            }
        }
    }
}
