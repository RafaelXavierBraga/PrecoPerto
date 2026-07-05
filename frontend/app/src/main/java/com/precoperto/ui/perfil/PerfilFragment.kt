package com.precoperto.ui.perfil

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.precoperto.R
import com.precoperto.databinding.FragmentPerfilBinding
import com.precoperto.ui.buscar.PerfilViewModelFactory
import com.precoperto.viewmodel.PerfilViewModel

class PerfilFragment : Fragment() {

    private var _binding: FragmentPerfilBinding? = null
    private val binding get() = _binding!!

    // false = modo login | true = modo cadastro
    private var modoCadastro = false

    private val viewModel: PerfilViewModel by viewModels {
        PerfilViewModelFactory(requireContext())
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPerfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarObservers()
        viewModel.verificarLogin()
        aplicarModo()

        // Botão de ação principal: faz login OU cadastro conforme o modo atual
        binding.btnAcaoPrincipal.setOnClickListener {
            if (modoCadastro) realizarCadastro() else realizarLogin()
        }

        // Link que alterna entre login e cadastro
        binding.btnAlternarModo.setOnClickListener {
            modoCadastro = !modoCadastro
            aplicarModo()
        }

        // Continuar como visitante
        binding.btnVisitante.setOnClickListener {
            Toast.makeText(requireContext(), "Modo visitante ativado", Toast.LENGTH_SHORT).show()
        }

        binding.btnSair.setOnClickListener { viewModel.logout() }
    }

    // Ajusta os textos e a visibilidade do campo Nome conforme o modo
    private fun aplicarModo() {
        if (modoCadastro) {
            binding.tvTituloAuth.text = getString(R.string.titulo_cadastro)
            binding.tvSubtituloAuth.text = getString(R.string.subtitulo_cadastro)
            binding.containerNome.visibility = View.VISIBLE
            binding.btnAcaoPrincipal.text = getString(R.string.btn_criar_conta)
            binding.btnAlternarModo.text = getString(R.string.link_para_login)
        } else {
            binding.tvTituloAuth.text = getString(R.string.titulo_login)
            binding.tvSubtituloAuth.text = getString(R.string.subtitulo_login)
            binding.containerNome.visibility = View.GONE
            binding.btnAcaoPrincipal.text = getString(R.string.btn_entrar)
            binding.btnAlternarModo.text = getString(R.string.link_para_cadastro)
        }
    }

    private fun realizarLogin() {
        val email = binding.editEmail.text.toString().trim()
        val senha = binding.editSenha.text.toString().trim()

        if (email.isBlank() || senha.isBlank()) {
            Toast.makeText(requireContext(), "Preencha email e senha", Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.login(email, senha)
    }

    private fun realizarCadastro() {
        val nome = binding.editNome.text.toString().trim()
        val email = binding.editEmail.text.toString().trim()
        val senha = binding.editSenha.text.toString().trim()

        if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
            Toast.makeText(requireContext(), "Preencha todos os campos", Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.registrar(nome, email, senha)
    }

    private fun configurarObservers() {
        viewModel.logado.observe(viewLifecycleOwner) { logado ->
            binding.layoutDeslogado.visibility = if (logado) View.GONE else View.VISIBLE
            binding.layoutLogado.visibility = if (logado) View.VISIBLE else View.GONE
        }

        viewModel.usuario.observe(viewLifecycleOwner) { usuario ->
            usuario?.let {
                binding.tvNomeUsuario.text = it.nome
                binding.tvEmailUsuario.text = it.email
                binding.tvAvatarGrande.text = it.nome.split(" ")
                    .take(2).mapNotNull { w -> w.firstOrNull() }.joinToString("").uppercase()
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.btnAcaoPrincipal.isEnabled = !loading
        }

        viewModel.erro.observe(viewLifecycleOwner) { erro ->
            erro?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.limparErro()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
