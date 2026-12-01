package br.com.frotamax.mobile.ui.checklist
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.*
import br.com.frotamax.mobile.R
import br.com.frotamax.mobile.databinding.FragmentChecklistBinding
import br.com.frotamax.mobile.databinding.ItemChecklistBinding
import br.com.frotamax.mobile.domain.rules.RegraChecklist
import br.com.frotamax.mobile.ui.FrotaViewModel
import br.com.frotamax.mobile.ui.operacao.OperacaoViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
/** RF04 — checklist das condições do veículo selecionado. */
class ChecklistFragment : Fragment(R.layout.fragment_checklist) {
    private val sessao: FrotaViewModel by activityViewModels()
    private val model: OperacaoViewModel by viewModels()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentChecklistBinding.bind(view)
        val atual = sessao.sessao.value
        binding.vehicle.text = atual.veiculo?.let { "${it.placa} • ${it.modelo}" } ?: getString(R.string.no_vehicle)
        val rascunho = model.rascunhoChecklist
        val linhas = RegraChecklist.ITENS.map { item ->
            val linha = ItemChecklistBinding.inflate(layoutInflater, binding.items, false)
            linha.root.isSaveFromParentEnabled = false
            linha.name.text = item
            val salvo = rascunho[item]
            linha.note.setText(salvo?.observacao.orEmpty())
            when (salvo?.condicao) {
                RegraChecklist.OK -> linha.condition.check(R.id.ok)
                RegraChecklist.ATENCAO -> linha.condition.check(R.id.attention)
                RegraChecklist.PROBLEMA -> linha.condition.check(R.id.problem)
            }
            fun condicao(): String? = when (linha.condition.checkedButtonId) {
                R.id.ok -> RegraChecklist.OK
                R.id.attention -> RegraChecklist.ATENCAO
                R.id.problem -> RegraChecklist.PROBLEMA
                else -> null
            }
            fun atualizar() {
                val c = condicao()
                linha.noteLayout.isVisible = c != null && c != RegraChecklist.OK
                val resposta = RegraChecklist.Resposta(item, c, linha.note.text.toString())
                rascunho[item] = resposta
                if (RegraChecklist.validar(listOf(resposta)).isEmpty()) model.limparErroItem(item)
            }
            linha.condition.addOnButtonCheckedListener { _, _, _ -> atualizar() }
            linha.note.doAfterTextChanged { atualizar() }
            atualizar()
            binding.items.addView(linha.root)
            item to linha
        }.toMap()
        binding.back.setOnClickListener { parentFragmentManager.popBackStack() }
        binding.save.setOnClickListener {
            val respostas = RegraChecklist.ITENS.map { rascunho[it] ?: RegraChecklist.Resposta(it, null, "") }
            model.salvarChecklist(atual.usuario?.id, atual.veiculo?.id, respostas, binding.general.text.toString())
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.estado.collect { e ->
                    binding.progress.isVisible = e.salvando
                    binding.save.isEnabled = !e.salvando
                    linhas.forEach { (item, linha) ->
                        val erro = e.errosChecklist[item]
                        linha.error.isVisible = erro != null
                        linha.error.text = erro
                    }
                    e.erro?.let { msg -> model.consumirMensagens(); Snackbar.make(view, msg, Snackbar.LENGTH_LONG).show() }
                    e.concluida?.let { msg ->
                        model.consumirMensagens()
                        model.rascunhoChecklist.clear()
                        Snackbar.make(requireActivity().findViewById(R.id.root), msg, Snackbar.LENGTH_LONG).show()
                        parentFragmentManager.popBackStack()
                    }
                }
            }
        }
    }
}
