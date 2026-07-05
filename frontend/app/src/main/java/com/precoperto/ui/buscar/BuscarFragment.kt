package com.precoperto.ui.buscar

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.precoperto.R
import com.precoperto.databinding.FragmentBuscarBinding
import com.precoperto.ui.ScannerFragment
import com.precoperto.viewmodel.BuscarViewModel

class BuscarFragment : Fragment() {

    private var _binding: FragmentBuscarBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BuscarViewModel by viewModels {
        BuscarViewModelFactory(requireContext())
    }

    private lateinit var adapter: ProdutoAdapter

    private val requestLocation =
        registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
        ) { granted -> if (granted) viewModel.buscarLocalizacao() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBuscarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarRecyclerView()
        configurarObservers()
        configurarBusca()
        configurarFiltros()
        solicitarLocalizacao()
    }

    private fun configurarRecyclerView() {
        // O resultado da busca já vem com supermercado, preço e distância;
        // não há mais o passo intermediário de "ver preços".
        adapter = ProdutoAdapter()
        binding.recyclerResultados.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerResultados.adapter = adapter
    }

    private fun configurarObservers() {
        viewModel.produtos.observe(viewLifecycleOwner) { produtos ->
            adapter.submitList(produtos)
            val vazio = produtos.isEmpty()
            binding.layoutHint.visibility = if (vazio) View.VISIBLE else View.GONE
            binding.recyclerResultados.visibility = if (vazio) View.GONE else View.VISIBLE
        }
        viewModel.erro.observe(viewLifecycleOwner) { erro ->
            erro?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.limparErro()
            }
        }
    }

    private fun configurarBusca() {
        binding.editBusca.doAfterTextChanged { text ->
            val query = text.toString().trim()
            val ehCodigo = query.all { it.isDigit() } && query.length in 8..14
            binding.tvScanIndicator.visibility = if (ehCodigo) View.VISIBLE else View.GONE
            if (ehCodigo) binding.tvScanIndicator.text = "Código detectado: $query"

            if (query.length >= 2) {
                if (ehCodigo) viewModel.buscarPorBarcode(query)
                else viewModel.buscarPorNome(query)
            } else {
                binding.layoutHint.visibility = View.VISIBLE
                binding.recyclerResultados.visibility = View.GONE
            }
        }

        binding.btnScan.setOnClickListener { abrirScanner() }
    }

    private fun configurarFiltros() {
        binding.chipDistancia.setOnClickListener {
            selecionarFiltro(0)
            viewModel.definirOrdenacao(BuscarViewModel.Ordenacao.DISTANCIA)
        }
        binding.chipPreco.setOnClickListener {
            selecionarFiltro(1)
            viewModel.definirOrdenacao(BuscarViewModel.Ordenacao.PRECO)
        }
        binding.chipBeneficio.setOnClickListener {
            selecionarFiltro(2)
            viewModel.definirOrdenacao(BuscarViewModel.Ordenacao.CUSTO_BENEFICIO)
        }
    }

    private fun selecionarFiltro(indice: Int) {
        val chips = listOf(binding.chipDistancia, binding.chipPreco, binding.chipBeneficio)
        chips.forEachIndexed { i, chip ->
            if (i == indice) {
                chip.setBackgroundResource(R.drawable.bg_chip_selected)
                chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_normal)
                chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
            }
        }
    }

    private fun abrirScanner() {
        parentFragmentManager.setFragmentResultListener(
            "scanner_result", viewLifecycleOwner
        ) { _, bundle ->
            val codigo = bundle.getString("codigo") ?: return@setFragmentResultListener
            binding.editBusca.setText(codigo)
            viewModel.buscarPorBarcode(codigo)
        }
        findNavController().navigate(R.id.scannerFragment)
    }

    private fun solicitarLocalizacao() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {
            viewModel.buscarLocalizacao()
        } else {
            requestLocation.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
