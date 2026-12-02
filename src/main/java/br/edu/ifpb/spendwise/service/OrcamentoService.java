package br.edu.ifpb.spendwise.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import br.edu.ifpb.spendwise.model.Categoria;
import br.edu.ifpb.spendwise.model.Transacao;
import br.edu.ifpb.spendwise.repository.CategoriaRepository;
import br.edu.ifpb.spendwise.repository.TransacaoRepository;

@Service
public class OrcamentoService {
    private final CategoriaRepository categorias;
    private final TransacaoRepository transacoes;
    public OrcamentoService(CategoriaRepository categorias, TransacaoRepository transacoes) {
        this.categorias = categorias;
        this.transacoes = transacoes;
    }
    public List<LinhaOrcamento> gerar(Long usuarioId, int ano) {
        if (ano < 1900 || ano > 2200) throw new IllegalArgumentException("Ano inválido");
        List<Categoria> todas = categorias.findAll();
        todas.sort(Comparator.comparingInt((Categoria c) -> c.getNatureza().ordinal())
            .thenComparing(Categoria::getOrdem).thenComparing(Categoria::getNome));
        Map<Long, LinhaOrcamento> mapa = new LinkedHashMap<>();
        for (Categoria c : todas) mapa.put(c.getId(), new LinhaOrcamento(c));
        for (Transacao t : transacoes.findByContaCorrentistaIdAndDataBetween(usuarioId,
                LocalDate.of(ano, 1, 1), LocalDate.of(ano, 12, 31))) {
            LinhaOrcamento linha = mapa.get(t.getCategoria().getId());
            if (linha != null) linha.adicionar(t.getData().getMonthValue(), t.getValor());
        }
        return new ArrayList<>(mapa.values());
    }
    public static class LinhaOrcamento {
        private final Categoria categoria;
        private final List<BigDecimal> meses = new ArrayList<>();
        private BigDecimal total = BigDecimal.ZERO;
        public LinhaOrcamento(Categoria categoria) {
            this.categoria = categoria;
            for (int i = 0; i < 12; i++) meses.add(BigDecimal.ZERO);
        }
        public void adicionar(int mes, BigDecimal valor) {
            int indice = mes - 1;
            meses.set(indice, meses.get(indice).add(valor));
            total = total.add(valor);
        }
        public Categoria getCategoria() { return categoria; }
        public List<BigDecimal> getMeses() { return meses; }
        public BigDecimal getTotal() { return total; }
    }
}
