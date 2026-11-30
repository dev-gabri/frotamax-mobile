package br.com.frotamax.mobile.ui.history
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.*
import br.com.frotamax.mobile.R
import br.com.frotamax.mobile.databinding.FragmentHistoryBinding
import br.com.frotamax.mobile.databinding.ItemHistoryBinding
import br.com.frotamax.mobile.ui.FrotaViewModel
import br.com.frotamax.mobile.ui.common.Formatos
import br.com.frotamax.mobile.ui.operacao.OperacaoViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
/** Consulta dos registros do veículo e exportação CSV para o Departamento de Frotas. */
class HistoryFragment : Fragment(R.layout.fragment_history) {
    private val sessao: FrotaViewModel by activityViewModels()
    private val model: OperacaoViewModel by viewModels()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentHistoryBinding.bind(view)
        val veiculo = sessao.sessao.value.veiculo
        binding.vehicle.text = veiculo?.let { "${it.placa} • ${it.modelo}" } ?: getString(R.string.no_vehicle)
        veiculo?.let { model.carregarHistorico(it.id) }
        binding.back.setOnClickListener { parentFragmentManager.popBackStack() }
        binding.export.setOnClickListener { model.exportar() }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.estado.collect { e ->
                    binding.progress.isVisible = e.salvando
                    binding.export.isEnabled = !e.salvando
                    e.historico?.let { lista ->
                        binding.empty.isVisible = lista.isEmpty()
                        binding.list.removeAllViews()
                        lista.forEach { r ->
                            val item = ItemHistoryBinding.inflate(layoutInflater, binding.list, false)
                            item.type.text = r.tipo
                            item.date.text = getString(R.string.history_item_when, Formatos.dataHora(r.dataHora), r.usuario)
                            item.detail.text = r.detalhe
                            binding.list.addView(item.root)
                        }
                    }
                    e.erro?.let { msg -> model.consumirMensagens(); Snackbar.make(view, msg, Snackbar.LENGTH_LONG).show() }
                    e.arquivoExportado?.let { uri ->
                        model.consumirExportacao()
                        val envio = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.export_share))
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        try { startActivity(Intent.createChooser(envio, getString(R.string.export_share))) }
                        catch (e: ActivityNotFoundException) { Snackbar.make(view, R.string.export_none, Snackbar.LENGTH_LONG).show() }
                    }
                }
            }
        }
    }
}
