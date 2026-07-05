package com.precoperto.ui.registrar

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.*
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.precoperto.R
import com.precoperto.databinding.FragmentRegistrarBinding
import com.precoperto.model.Supermercado
import com.precoperto.security.TokenManager
import com.precoperto.ui.ScannerFragment
import com.precoperto.ui.buscar.RegistrarViewModelFactory
import com.precoperto.viewmodel.RegistrarViewModel
import kotlinx.coroutines.launch
import java.io.File

class RegistrarFragment : Fragment() {

    private var _binding: FragmentRegistrarBinding? = null
    private val binding get() = _binding!!
    private var fotoUri: Uri? = null
    private var fotoFile: File? = null

    // Supermercados carregados do backend (cadastrados pelo admin).
    private var supermercados: List<Supermercado> = emptyList()

    // Forma de venda e unidade: rótulos exibidos x valores enviados ao backend.
    private val formasVendaLabels = listOf("Unidade", "Peso (a granel)", "Pacote")
    private val formasVendaValores = listOf("UNIDADE", "PESO", "PACOTE")
    private val unidadesLabels = listOf("un", "g", "kg", "ml", "L")
    private val unidadesValores = listOf("UN", "G", "KG", "ML", "L")

    private val viewModel: RegistrarViewModel by viewModels {
        RegistrarViewModelFactory(requireContext())
    }

    private val tokenManager by lazy { TokenManager(requireContext()) }

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    fotoUri = uri
                    fotoFile = uriParaFile(uri)
                    Glide.with(this).load(uri).into(binding.imgFotoPreview)
                    binding.imgFotoPreview.visibility = View.VISIBLE
                    binding.tvFotoLabel.text = getString(R.string.foto_trocar)
                }
            }
        }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegistrarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarSpinnersFixos()
        configurarObservers()
        viewModel.carregarSupermercados()
        viewModel.capturarLocalizacao()

        binding.btnFazerLogin.setOnClickListener {
            requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(
                R.id.bottom_navigation
            ).selectedItemId = R.id.perfilFragment
        }

        binding.areaFoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImage.launch(intent)
        }

        binding.btnScanCodigo.setOnClickListener {
            // Guarda o callback no ViewModel ou via FragmentResult antes de navegar
            parentFragmentManager.setFragmentResultListener(
                "scanner_result", viewLifecycleOwner
            ) { _, bundle ->
                val codigo = bundle.getString("codigo") ?: return@setFragmentResultListener
                binding.editCodBarras.setText(codigo)
                binding.tvScannedTag.visibility = View.VISIBLE
                binding.tvScannedTag.text = "Código lido: $codigo"
            }
            findNavController().navigate(R.id.scannerFragment)
        }

        binding.btnSalvar.setOnClickListener { salvar() }
    }

    override fun onResume() {
        super.onResume()
        verificarLogin()
    }

    private fun verificarLogin() {
        lifecycleScope.launch {
            val logado = tokenManager.isLogado()
            if (_binding == null) return@launch
            if (logado) {
                binding.layoutForm.visibility = View.VISIBLE
                binding.layoutLoginAviso.visibility = View.GONE
            } else {
                binding.layoutForm.visibility = View.GONE
                binding.layoutLoginAviso.visibility = View.VISIBLE
            }
        }
    }

    private fun configurarSpinnersFixos() {
        binding.spinnerFormaVenda.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, formasVendaLabels
        )
        binding.spinnerUnidade.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, unidadesLabels
        )
    }

    private fun configurarSpinnerSupermercados(lista: List<Supermercado>) {
        supermercados = lista
        val itens = mutableListOf("Selecione...")
        itens.addAll(lista.map { it.nome })
        binding.spinnerSupermercado.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, itens
        )
    }

    private fun salvar() {
        lifecycleScope.launch {
            if (!tokenManager.isLogado()) {
                Toast.makeText(requireContext(), "Você precisa estar logado para registrar preços", Toast.LENGTH_SHORT).show()
                verificarLogin()
                return@launch
            }
            efetuarSalvamento()
        }
    }

    private fun efetuarSalvamento() {
        val nome = binding.editProduto.text.toString().trim()
        val marca = binding.editMarca.text.toString().trim().ifBlank { null }
        val cod = binding.editCodBarras.text.toString().trim().ifBlank { null }
        val valorStr = binding.editPreco.text.toString().trim()
        val qtdStr = binding.editQuantidade.text.toString().trim()
        val mktPos = binding.spinnerSupermercado.selectedItemPosition

        if (nome.isBlank() || valorStr.isBlank() || mktPos == 0 || qtdStr.isBlank()) {
            Toast.makeText(requireContext(), "Preencha todos os campos obrigatórios", Toast.LENGTH_SHORT).show()
            return
        }

        val valor = valorStr.replace(",", ".").toDoubleOrNull() ?: run {
            Toast.makeText(requireContext(), "Valor inválido", Toast.LENGTH_SHORT).show()
            return
        }
        val quantidade = qtdStr.replace(",", ".").toDoubleOrNull() ?: run {
            Toast.makeText(requireContext(), "Quantidade inválida", Toast.LENGTH_SHORT).show()
            return
        }

        // mktPos - 1 porque a posição 0 é o placeholder "Selecione..."
        val supermercado = supermercados.getOrNull(mktPos - 1) ?: run {
            Toast.makeText(requireContext(), "Selecione um supermercado", Toast.LENGTH_SHORT).show()
            return
        }

        val tipoVenda = formasVendaValores[binding.spinnerFormaVenda.selectedItemPosition]
        val unidade = unidadesValores[binding.spinnerUnidade.selectedItemPosition]

        viewModel.registrarProduto(
            nome = nome,
            marca = marca,
            codBarras = cod,
            tipoVenda = tipoVenda,
            quantidade = quantidade,
            unidadeMedida = unidade,
            preco = valor,
            supermercadoId = supermercado.id,
            fotoFile = fotoFile
        )
    }

    private fun configurarObservers() {
        viewModel.supermercados.observe(viewLifecycleOwner) { lista ->
            configurarSpinnerSupermercados(lista)
        }
        viewModel.localizacao.observe(viewLifecycleOwner) { loc ->
            if (_binding == null) return@observe
            binding.tvGpsInfo.text = if (loc != null)
                "📍  Localização capturada"
            else
                "📍  Localização indisponível"
        }
        viewModel.produtoSalvo.observe(viewLifecycleOwner) { salvo ->
            if (salvo) {
                binding.layoutSucesso.visibility = View.VISIBLE
                binding.root.postDelayed({
                    if (_binding != null) binding.layoutSucesso.visibility = View.GONE
                }, 2500)
                limparFormulario()
            }
        }
        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.btnSalvar.isEnabled = !loading
        }
        viewModel.erro.observe(viewLifecycleOwner) { erro ->
            erro?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.limparErro()
            }
        }
    }

    private fun limparFormulario() {
        binding.editProduto.text?.clear()
        binding.editMarca.text?.clear()
        binding.editCodBarras.text?.clear()
        binding.editPreco.text?.clear()
        binding.editQuantidade.text?.clear()
        binding.spinnerSupermercado.setSelection(0)
        binding.spinnerFormaVenda.setSelection(0)
        binding.spinnerUnidade.setSelection(0)
        binding.imgFotoPreview.visibility = View.GONE
        binding.tvScannedTag.visibility = View.GONE
        binding.tvFotoLabel.text = getString(R.string.foto_opcional)
        fotoUri = null; fotoFile = null
    }

    private fun uriParaFile(uri: Uri): File? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return null
            val tempFile = File.createTempFile("foto_produto", ".jpg", requireContext().cacheDir)
            tempFile.outputStream().use { output -> inputStream.copyTo(output) }
            tempFile
        } catch (e: Exception) {
            null
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
