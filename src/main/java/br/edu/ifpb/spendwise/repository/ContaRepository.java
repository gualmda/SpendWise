package br.edu.ifpb.spendwise.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.ifpb.spendwise.model.Conta;

public interface ContaRepository extends JpaRepository<Conta, Long> {
    List<Conta> findAllByOrderByDescricaoAsc();
    Page<Conta> findAllByOrderByDescricaoAsc(Pageable pageable);
    Page<Conta> findByCorrentistaIdOrderByDescricaoAsc(Long correntistaId, Pageable pageable);
    List<Conta> findAllByCorrentistaIdOrderByDescricaoAsc(Long correntistaId);
    Optional<Conta> findByIdAndCorrentistaId(Long id, Long correntistaId);
}
