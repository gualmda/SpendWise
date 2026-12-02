package br.edu.ifpb.spendwise.service;

import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.edu.ifpb.spendwise.model.Categoria;
import br.edu.ifpb.spendwise.repository.CategoriaRepository;

@Service
public class CategoriaService {
    private final CategoriaRepository repo;
    public CategoriaService(CategoriaRepository repo) { this.repo = repo; }
    public Page<Categoria> listar(Pageable pageable) { return repo.findAllByOrderByNaturezaAscOrdemAsc(pageable); }
    public Categoria buscar(Long id) { return repo.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada")); }
    public List<Categoria> listarAtivas() {
        List<Categoria> categorias = repo.findByAtivaTrue();
        categorias.sort(Comparator.comparingInt((Categoria c) -> c.getNatureza().ordinal())
            .thenComparing(Categoria::getOrdem).thenComparing(Categoria::getNome));
        return categorias;
    }
    @Transactional
    public Categoria salvar(Categoria dados) {
        dados.setId(null);
        dados.setAtiva(true);
        return repo.save(dados);
    }
    @Transactional
    public Categoria atualizar(Categoria dados) {
        Categoria atual = buscar(dados.getId());
        atual.setNome(dados.getNome());
        atual.setNatureza(dados.getNatureza());
        atual.setOrdem(dados.getOrdem());
        return repo.save(atual);
    }
    @Transactional
    public void desativar(Long id) {
        Categoria atual = buscar(id);
        atual.setAtiva(false);
        repo.save(atual);
    }
}
