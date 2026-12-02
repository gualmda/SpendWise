package br.edu.ifpb.spendwise.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.ifpb.spendwise.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByAtivaTrue();
    Page<Categoria> findAllByOrderByNaturezaAscOrdemAsc(Pageable pageable);
}
