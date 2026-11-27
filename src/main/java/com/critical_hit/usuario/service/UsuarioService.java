package com.critical_hit.usuario.service;

import com.critical_hit.lib.dto.usuario.AtualizarUsuarioRequest;
import com.critical_hit.lib.dto.usuario.JogoAdquiridoResponse;
import com.critical_hit.lib.dto.usuario.LoginRequest;
import com.critical_hit.lib.dto.usuario.LoginResponse;
import com.critical_hit.lib.dto.usuario.UsuarioRequest;
import com.critical_hit.lib.dto.usuario.UsuarioResponse;
import com.critical_hit.usuario.exception.RegraDeNegocioException;
import com.critical_hit.usuario.model.JogoAdquirido;
import com.critical_hit.usuario.model.Usuario;
import com.critical_hit.usuario.repository.JogoAdquiridoRepository;
import com.critical_hit.usuario.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final JogoAdquiridoRepository jogosAdquiridos;

    public UsuarioService(UsuarioRepository usuarios, JogoAdquiridoRepository jogosAdquiridos) {
        this.usuarios = usuarios;
        this.jogosAdquiridos = jogosAdquiridos;
    }

    @Transactional
    public UsuarioResponse cadastrar(UsuarioRequest request) {
        validarEmailLivre(request.email());
        var usuario = new Usuario();
        usuario.setNome(request.nome());
        usuario.setEmail(request.email());
        usuario.setSenhaHash(SenhaHasher.gerar(request.senha()));
        usuario.setGenero(request.genero());
        usuario.setDataNascimento(request.dataNascimento());
        return paraResponse(usuarios.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(String nome) {
        var lista = (nome == null || nome.isBlank())
                ? usuarios.findAll()
                : usuarios.findByNomeContainingIgnoreCase(nome);
        return lista.stream().map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return paraResponse(buscar(id));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, AtualizarUsuarioRequest request) {
        var usuario = buscar(id);
        if (request.email() != null && !request.email().equalsIgnoreCase(usuario.getEmail())) {
            validarEmailLivre(request.email());
            usuario.setEmail(request.email());
        }
        if (request.nome() != null) usuario.setNome(request.nome());
        if (request.senha() != null) usuario.setSenhaHash(SenhaHasher.gerar(request.senha()));
        if (request.genero() != null) usuario.setGenero(request.genero());
        if (request.dataNascimento() != null) usuario.setDataNascimento(request.dataNascimento());
        return paraResponse(usuario);
    }

    @Transactional
    public void excluir(Long id) {
        usuarios.delete(buscar(id));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        var usuario = usuarios.findByEmailIgnoreCase(request.email())
                .filter(u -> SenhaHasher.confere(request.senha(), u.getSenhaHash()))
                .orElseThrow(() -> new RegraDeNegocioException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos"));
        return new LoginResponse(usuario.getId(), usuario.getNome(), usuario.getEmail());
    }

    @Transactional
    public UsuarioResponse depositar(Long id, BigDecimal valor) {
        var usuario = buscarParaAlterarCarteira(id);
        usuario.setCarteira(usuario.getCarteira().add(valor));
        return paraResponse(usuario);
    }

    @Transactional
    public List<JogoAdquiridoResponse> registrarCompra(Long id, BigDecimal valorTotal, List<Long> jogoIds) {
        var usuario = buscarParaAlterarCarteira(id);
        var ids = jogoIds.stream().distinct().toList();

        if (!jogosAdquiridos.findByUsuarioIdAndJogoIdIn(id, ids).isEmpty()) {
            throw new RegraDeNegocioException(HttpStatus.CONFLICT, "O usuário já possui um dos jogos da compra");
        }
        if (usuario.getCarteira().compareTo(valorTotal) < 0) {
            throw new RegraDeNegocioException(HttpStatus.UNPROCESSABLE_ENTITY, "Saldo insuficiente na carteira");
        }

        usuario.setCarteira(usuario.getCarteira().subtract(valorTotal));
        var agora = LocalDateTime.now();
        var novos = ids.stream().map(jogoId -> {
            var jogo = new JogoAdquirido();
            jogo.setUsuarioId(id);
            jogo.setJogoId(jogoId);
            jogo.setDataAquisicao(agora);
            return jogo;
        }).toList();
        return jogosAdquiridos.saveAll(novos).stream().map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<JogoAdquiridoResponse> listarJogosAdquiridos(Long id) {
        buscar(id);
        return jogosAdquiridos.findByUsuarioId(id).stream().map(this::paraResponse).toList();
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(this::naoEncontrado);
    }

    private Usuario buscarParaAlterarCarteira(Long id) {
        return usuarios.buscarParaAlterarCarteira(id).orElseThrow(this::naoEncontrado);
    }

    private RegraDeNegocioException naoEncontrado() {
        return new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Usuário não encontrado");
    }

    private void validarEmailLivre(String email) {
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new RegraDeNegocioException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
    }

    private UsuarioResponse paraResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getGenero(),
                u.getDataNascimento(), u.getCarteira());
    }

    private JogoAdquiridoResponse paraResponse(JogoAdquirido j) {
        return new JogoAdquiridoResponse(j.getJogoId(), j.getDataAquisicao());
    }
}
