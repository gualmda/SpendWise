package br.edu.ifpb.spendwise.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.ifpb.spendwise.model.Transacao;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    Page<Transacao> findByContaIdAndDataBetweenOrderByDataDesc(Long contaId, LocalDate inicio, LocalDate fim, Pageable pageable);
    List<Transacao> findByContaCorrentistaIdAndDataBetween(Long correntistaId, LocalDate inicio, LocalDate fim);
}
