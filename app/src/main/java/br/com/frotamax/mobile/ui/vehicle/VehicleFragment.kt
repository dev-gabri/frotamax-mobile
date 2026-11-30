package br.com.frotamax.mobile.ui.vehicle
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.*
import br.com.frotamax.mobile.R
import br.com.frotamax.mobile.data.local.entity.Veiculo
import br.com.frotamax.mobile.databinding.FragmentVehicleBinding
import br.com.frotamax.mobile.ui.FrotaViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
class VehicleFragment : Fragment(R.layout.fragment_vehicle) {
    private val model: FrotaViewModel by activityViewModels()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentVehicleBinding.bind(view)
        var vehicles = emptyList<Veiculo>()
        fun render() {
            val query = binding.search.text.toString().trim()
            val visible = vehicles.filter { it.placa.contains(query, true) || it.modelo.contains(query, true) }
            binding.empty.isVisible = visible.isEmpty()
            binding.list.removeAllViews()
            visible.forEach { vehicle ->
                val button = layoutInflater.inflate(R.layout.item_vehicle, binding.list, false) as MaterialButton
                button.text = getString(R.string.vehicle_description, vehicle.placa, vehicle.modelo, vehicle.identificacao, vehicle.situacao)
                button.setOnClickListener { model.selecionar(vehicle.id) }
                binding.list.addView(button)
            }
        }
        binding.back.setOnClickListener { parentFragmentManager.popBackStack() }
        binding.search.doAfterTextChanged { render() }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    model.veiculos.catch { binding.empty.isVisible = true; binding.empty.setText(R.string.load_error) }.collect { vehicles = it; render() }
                }
                launch {
                    model.sessao.collect {
                        for (index in 0 until binding.list.childCount) binding.list.getChildAt(index).isEnabled = !it.selecionando
                        if (it.erro != null) Snackbar.make(view, it.erro, Snackbar.LENGTH_LONG).show()
                        if (it.selecaoConcluida) { model.consumirSelecao(); parentFragmentManager.popBackStack() }
                    }
                }
            }
        }
    }
}
