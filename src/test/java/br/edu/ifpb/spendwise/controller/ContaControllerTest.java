package br.edu.ifpb.spendwise.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.repository.ContaRepository;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:contas-stage1;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ContaControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired CorrentistaRepository correntistaRepository;
    @Autowired ContaRepository contaRepository;
    private Long correntistaId;

    @BeforeEach
    void prepararCorrentista() {
        Correntista c = correntistaRepository.findAll().stream()
            .filter(item -> item.getLogin().equals("ana-stage1"))
            .findFirst()
            .orElseGet(() -> {
                Correntista novo = new Correntista();
                novo.setNome("Ana");
                novo.setLogin("ana-stage1");
                novo.setSenha("123");
                return correntistaRepository.save(novo);
            });
        correntistaId = c.getId();
    }

    @Test
    void listaTodasAsContasSemPaginacao() throws Exception {
        mockMvc.perform(get("/contas")
                .sessionAttr("usuarioId", correntistaId)
                .sessionAttr("usuarioAdmin", false))
            .andExpect(status().isOk())
            .andExpect(view().name("contas/list"))
            .andExpect(model().attributeExists("contas"));
    }

    @Test
    void criaContaAssociadaAoCorrentistaComPrg() throws Exception {
        mockMvc.perform(post("/contas/save")
                .sessionAttr("usuarioId", correntistaId)
                .sessionAttr("usuarioAdmin", false)
                .param("numero", "3212-1")
                .param("descricao", "Minha conta")
                .param("tipo", "CORRENTE")
                .param("correntistaId", correntistaId.toString()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contas"));

        assertThat(contaRepository.findAll())
            .anyMatch(c -> c.getCorrentista().getId().equals(correntistaId));
    }
}
