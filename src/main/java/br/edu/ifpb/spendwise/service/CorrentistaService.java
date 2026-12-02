package br.edu.ifpb.spendwise.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;

@Service
public class CorrentistaService {
    private final CorrentistaRepository repo;
    private final PasswordEncoder encoder;
    public CorrentistaService(CorrentistaRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }
    public Page<Correntista> listar(Pageable pageable) { return repo.findAllByOrderByNomeAsc(pageable); }
    public List<Correntista> listarTodos() { return repo.findAllByOrderByNomeAsc(); }
    public Correntista buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Correntista não encontrado"));
    }
    @Transactional
    public Correntista salvar(Correntista dados) {
        if (repo.existsByLogin(dados.getLogin())) throw new IllegalArgumentException("Login já cadastrado");
        dados.setId(null);
        dados.setAdmin(false);
        dados.setBloqueado(false);
        dados.setSenha(encoder.encode(dados.getSenha()));
        return repo.save(dados);
    }
    @Transactional
    public Correntista atualizar(Correntista dados) {
        Correntista existente = buscar(dados.getId());
        if (existente.isAdmin()) throw new AccessDeniedException("O administrador inicial não pode ser editado");
        if (repo.findByLogin(dados.getLogin()).filter(c -> !c.getId().equals(existente.getId())).isPresent()) {
            throw new IllegalArgumentException("Login já cadastrado");
        }
        existente.setNome(dados.getNome());
        existente.setLogin(dados.getLogin());
        existente.setSenha(encoder.encode(dados.getSenha()));
        return repo.save(existente);
    }
    @Transactional
    public void bloquear(Long id) {
        Correntista usuario = buscar(id);
        if (usuario.isAdmin()) throw new AccessDeniedException("O administrador não pode ser bloqueado");
        usuario.setBloqueado(true);
        repo.save(usuario);
    }
    @Transactional
    public void excluir(Long id) {
        Correntista usuario = buscar(id);
        if (usuario.isAdmin()) throw new AccessDeniedException("O administrador não pode ser excluído");
        repo.delete(usuario); // JPA CascadeType.ALL exclui contas e suas transações
    }
}
