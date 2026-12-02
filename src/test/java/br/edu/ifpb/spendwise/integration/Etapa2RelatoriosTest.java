package br.edu.ifpb.spendwise.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import br.edu.ifpb.spendwise.model.*;
import br.edu.ifpb.spendwise.repository.*;
import br.edu.ifpb.spendwise.service.OrcamentoService;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:relatoriosStage2;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class Etapa2RelatoriosTest {
    @Autowired MockMvc mvc;
    @Autowired CorrentistaRepository correntistas;
    @Autowired ContaRepository contas;
    @Autowired TransacaoRepository transacoes;
    @Autowired CategoriaRepository categorias;
    @Autowired OrcamentoService orcamento;

    @Test void filtraExtratoEAgregaOrcamentoPorCategoriaMes() throws Exception {
        Correntista c=new Correntista();c.setNome("Teste");c.setLogin("relatorio-usuario");c.setSenha("senha123");
        c=correntistas.save(c);
        Conta conta=new Conta();conta.setDescricao("Conta teste");conta.setNumero("TR001");
        conta.setTipo(TipoConta.CORRENTE);conta.setCorrentista(c);conta=contas.save(conta);
        Categoria cat=categorias.findAll().get(0);
        Transacao t=new Transacao();t.setDescricao("Compra específica");
        t.setData(LocalDate.of(2026,2,10));t.setValor(new BigDecimal("22.50"));
        t.setMovimento(Movimento.DEBITO);t.setCategoria(cat);t.setConta(conta);transacoes.save(t);
        mvc.perform(get("/extrato/{id}",conta.getId()).with(user("relatorio-usuario").roles("CORRENTISTA"))
                .param("dataInicial","2026-02-01").param("dataFinal","2026-02-28"))
            .andExpect(status().isOk());
        var linhas=orcamento.gerar(c.getId(),2026);
        var linha=linhas.stream().filter(l->l.getCategoria().getId().equals(cat.getId())).findFirst().orElseThrow();
        assertThat(linha.getMeses().get(1)).isEqualByComparingTo("22.50");
        assertThat(linha.getTotal()).isEqualByComparingTo("22.50");
    }
}
