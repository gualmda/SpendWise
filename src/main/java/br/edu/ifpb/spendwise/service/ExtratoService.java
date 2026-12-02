package br.edu.ifpb.spendwise.service;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import br.edu.ifpb.spendwise.model.Transacao;
import br.edu.ifpb.spendwise.repository.TransacaoRepository;

@Service
public class ExtratoService {
    private final TransacaoRepository transacoes;
    private final ContaService contas;
    public ExtratoService(TransacaoRepository transacoes, ContaService contas) {
        this.transacoes = transacoes;
        this.contas = contas;
    }
    public Page<Transacao> consultar(Long contaId, LocalDate inicial, LocalDate finalData,
                                     Pageable pageable, Long usuarioId, boolean admin) {
        contas.buscarAcessivel(contaId, usuarioId, admin);
        if ((inicial == null) != (finalData == null)) {
            throw new IllegalArgumentException("Informe as duas datas para filtrar o extrato");
        }
        if (inicial == null) {
            LocalDate hoje = LocalDate.now();
            inicial = hoje.with(TemporalAdjusters.firstDayOfMonth());
            finalData = hoje.with(TemporalAdjusters.lastDayOfMonth());
        }
        if (inicial.isAfter(finalData)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final");
        }
        return transacoes.findByContaIdAndDataBetweenOrderByDataDesc(contaId, inicial, finalData, pageable);
    }
}
