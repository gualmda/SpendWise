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
import br.edu.ifpb.spendwise.repository.ComentarioRepository;
import br.edu.ifpb.spendwise.repository.ContaRepository;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;
import br.edu.ifpb.spendwise.repository.TransacaoRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:comentarios-stage1;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ComentarioControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired CorrentistaRepository correntistaRepository;
    @Autowired ContaRepository contaRepository;
    @Autowired CategoriaRepository categoriaRepository;
    @Autowired TransacaoRepository transacaoRepository;
    @Autowired ComentarioRepository comentarioRepository;
    private Long transacaoId;
    private Long correntistaId;

    @BeforeEach
    void preparar() {
        Correntista c = new Correntista();
        c.setNome("Comentador");
        c.setLogin("coment-" + System.nanoTime());
        c.setSenha("123");
        c = correntistaRepository.save(c);
        correntistaId = c.getId();

        Categoria categoria = categoriaRepository.findByAtivaTrueOrderByNaturezaAscOrdemAsc().get(0);
        Conta conta = new Conta();
        conta.setNumero("1");
        conta.setDescricao("Conta comentário " + System.nanoTime());
        conta.setTipo(TipoConta.CORRENTE);
        conta.setCorrentista(c);
        conta = contaRepository.save(conta);

        Transacao t = new Transacao();
        t.setData(LocalDate.now());
        t.setDescricao("Teste");
        t.setValor(new BigDecimal("10.00"));
        t.setMovimento(Movimento.DEBITO);
        t.setConta(conta);
        t.setCategoria(categoria);
        transacaoId = transacaoRepository.save(t).getId();
    }

    @Test
    void criaEditaEExcluiComentarioComPrg() throws Exception {
        mockMvc.perform(post("/comentarios/save")
                .sessionAttr("usuarioId", correntistaId)
                .sessionAttr("usuarioAdmin", false)
                .param("transacaoId", transacaoId.toString())
                .param("texto", "Detalhe da transação"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contas"));

        var comentario = comentarioRepository.findByTransacaoId(transacaoId).orElseThrow();

        mockMvc.perform(post("/comentarios/update")
                .sessionAttr("usuarioId", correntistaId)
                .sessionAttr("usuarioAdmin", false)
                .param("id", comentario.getId().toString())
                .param("texto", "Detalhe alterado"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contas"));

        assertThat(comentarioRepository.findById(comentario.getId()).orElseThrow().getTexto())
            .isEqualTo("Detalhe alterado");

        mockMvc.perform(post("/comentarios/delete/{id}", comentario.getId())
                .sessionAttr("usuarioId", correntistaId)
                .sessionAttr("usuarioAdmin", false))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contas"));

        assertThat(comentarioRepository.findById(comentario.getId())).isEmpty();
    }
}
