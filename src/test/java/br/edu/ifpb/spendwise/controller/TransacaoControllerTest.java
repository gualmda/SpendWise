package br.edu.ifpb.spendwise.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.ifpb.spendwise.model.Categoria;
import br.edu.ifpb.spendwise.model.Conta;
import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.model.Movimento;
import br.edu.ifpb.spendwise.model.TipoConta;
import br.edu.ifpb.spendwise.model.Transacao;
import br.edu.ifpb.spendwise.repository.CategoriaRepository;
import br.edu.ifpb.spendwise.repository.ContaRepository;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;
import br.edu.ifpb.spendwise.repository.TransacaoRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:transacoes-stage1;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class TransacaoControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired CorrentistaRepository correntistaRepository;
    @Autowired ContaRepository contaRepository;
    @Autowired CategoriaRepository categoriaRepository;
    @Autowired TransacaoRepository transacaoRepository;
    private Long contaId;
    private Long categoriaId;
    private Long correntistaId;

    @BeforeEach
    void preparar() {
        Correntista c = new Correntista();
        c.setNome("Usuário");
        c.setLogin("trans-" + System.nanoTime());
        c.setSenha("123");
        c = correntistaRepository.save(c);
        correntistaId = c.getId();

        Conta conta = new Conta();
        conta.setNumero("1000-1");
        conta.setDescricao("Conta teste " + System.nanoTime());
        conta.setTipo(TipoConta.CORRENTE);
        conta.setCorrentista(c);
        contaId = contaRepository.save(conta).getId();

        Categoria categoria = categoriaRepository.findByAtivaTrueOrderByNaturezaAscOrdemAsc().get(0);
        categoriaId = categoria.getId();
    }

    @Test
    void criaTransacaoComPrgParaContas() throws Exception {
        mockMvc.perform(post("/transacoes/save")
                .sessionAttr("usuarioId", correntistaId)
                .sessionAttr("usuarioAdmin", false)
                .param("contaId", contaId.toString())
                .param("categoriaId", categoriaId.toString())
                .param("data", LocalDate.of(2026, 9, 29).toString())
                .param("descricao", "Curso")
                .param("valor", new BigDecimal("119.00").toString())
                .param("movimento", Movimento.DEBITO.name()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contas"));

        assertThat(transacaoRepository.findAll()).anyMatch(t -> t.getConta().getId().equals(contaId));
    }

    @Test
    void editaTransacaoComPrgParaContas() throws Exception {
        Categoria categoria = categoriaRepository.findById(categoriaId).orElseThrow();
        Conta conta = contaRepository.findById(contaId).orElseThrow();
        Transacao transacao = new Transacao();
        transacao.setData(LocalDate.of(2026, 9, 1));
        transacao.setDescricao("Antes");
        transacao.setValor(new BigDecimal("10.00"));
        transacao.setMovimento(Movimento.DEBITO);
        transacao.setConta(conta);
        transacao.setCategoria(categoria);
        transacao = transacaoRepository.save(transacao);

        mockMvc.perform(post("/transacoes/update")
                .sessionAttr("usuarioId", correntistaId)
                .sessionAttr("usuarioAdmin", false)
                .param("id", transacao.getId().toString())
                .param("contaId", contaId.toString())
                .param("categoriaId", categoriaId.toString())
                .param("data", "2026-09-29")
                .param("descricao", "Depois")
                .param("valor", "20.00")
                .param("movimento", "DEBITO"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contas"));

        assertThat(transacaoRepository.findById(transacao.getId()).orElseThrow().getDescricao()).isEqualTo("Depois");
    }
}
