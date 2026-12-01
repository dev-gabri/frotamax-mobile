package br.com.frotamax.mobile.ui.mileage
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.*
import br.com.frotamax.mobile.R
import br.com.frotamax.mobile.databinding.FragmentMileageBinding
import br.com.frotamax.mobile.ui.FrotaViewModel
import br.com.frotamax.mobile.ui.common.Formatos
import br.com.frotamax.mobile.ui.operacao.OperacaoViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
/** RF03 — registro de quilometragem do veículo selecionado. */
class MileageFragment : Fragment(R.layout.fragment_mileage) {
    private val sessao: FrotaViewModel by activityViewModels()
    private val model: OperacaoViewModel by viewModels()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentMileageBinding.bind(view)
        val atual = sessao.sessao.value
        val veiculo = atual.veiculo
        binding.vehicle.text = veiculo?.let { "${it.placa} • ${it.modelo}" } ?: getString(R.string.no_vehicle)
        veiculo?.let { model.carregarReferencia(it.id) }
        fun salvar(confirmado: Boolean = false) =
            model.registrarQuilometragem(atual.usuario?.id, veiculo?.id, binding.km.text.toString(), confirmado)
        binding.km.doAfterTextChanged { model.limparErroKm() }
        binding.back.setOnClickListener { parentFragmentManager.popBackStack() }
        binding.save.setOnClickListener { salvar() }
        binding.km.setOnEditorActionListener { _, action, _ -> if (action == EditorInfo.IME_ACTION_DONE) { salvar(); true } else false }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.estado.collect { e ->
                    binding.progress.isVisible = e.salvando
                    binding.save.isEnabled = !e.salvando
                    binding.reference.text = e.referenciaKm?.let { getString(R.string.mileage_reference, Formatos.km(it)) } ?: ""
                    binding.kmLayout.error = e.erro
                    e.confirmarSalto?.let { diferenca ->
                        model.consumirMensagens()
                        MaterialAlertDialogBuilder(requireContext())
                            .setTitle(R.string.mileage_confirm_title)
                            .setMessage(getString(R.string.mileage_confirm_text, Formatos.km(diferenca)))
                            .setNegativeButton(R.string.review, null)
                            .setPositiveButton(R.string.confirm) { _, _ -> salvar(confirmado = true) }
                            .show()
                    }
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
