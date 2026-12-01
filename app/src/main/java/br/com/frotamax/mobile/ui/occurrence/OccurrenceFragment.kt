package br.com.frotamax.mobile.ui.occurrence
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.*
import br.com.frotamax.mobile.R
import br.com.frotamax.mobile.databinding.FragmentOccurrenceBinding
import br.com.frotamax.mobile.domain.rules.RegraOcorrencia
import br.com.frotamax.mobile.ui.FrotaViewModel
import br.com.frotamax.mobile.ui.operacao.OperacaoViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
/** RF05 — registro de ocorrência ou irregularidade do veículo selecionado. */
class OccurrenceFragment : Fragment(R.layout.fragment_occurrence) {
    private val sessao: FrotaViewModel by activityViewModels()
    private val model: OperacaoViewModel by viewModels()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentOccurrenceBinding.bind(view)
        val atual = sessao.sessao.value
        binding.vehicle.text = atual.veiculo?.let { "${it.placa} • ${it.modelo}" } ?: getString(R.string.no_vehicle)
        val chips = RegraOcorrencia.TIPOS.map { tipo ->
            Chip(requireContext()).apply { id = View.generateViewId(); text = tipo; isCheckable = true; isSaveEnabled = false }
                .also { binding.types.addView(it) }
        }
        binding.types.setOnCheckedStateChangeListener { _, ids -> if (ids.isNotEmpty()) model.limparErroTipo() }
        binding.description.doAfterTextChanged { if (RegraOcorrencia.validarDescricao(it.toString()) == null) model.limparErroDescricao() }
        fun tipo(): String? = chips.firstOrNull { it.id == binding.types.checkedChipId }?.text?.toString()
        binding.back.setOnClickListener { parentFragmentManager.popBackStack() }
        binding.save.setOnClickListener { model.registrarOcorrencia(atual.usuario?.id, atual.veiculo?.id, tipo(), binding.description.text.toString()) }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.estado.collect { e ->
                    binding.progress.isVisible = e.salvando
                    binding.save.isEnabled = !e.salvando
                    binding.typeError.isVisible = e.erroTipo != null
                    binding.typeError.text = e.erroTipo
                    binding.descriptionLayout.error = e.erroDescricao
                    e.erro?.let { msg -> model.consumirMensagens(); Snackbar.make(view, msg, Snackbar.LENGTH_LONG).show() }
                    e.concluida?.let { msg ->
                        model.consumirMensagens()
                        Snackbar.make(requireActivity().findViewById(R.id.root), msg, Snackbar.LENGTH_LONG).show()
                        parentFragmentManager.popBackStack()
                    }
                }
            }
        }
    }
}
