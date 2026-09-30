package br.edu.ifpb.spendwise.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.ifpb.spendwise.repository.CorrentistaRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:correntistas-stage1;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class CorrentistaControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired CorrentistaRepository correntistaRepository;

    @Test
    void listaCorrentistasSemPaginacao() throws Exception {
        mockMvc.perform(get("/correntistas")
                .sessionAttr("usuarioId", 999L)
                .sessionAttr("usuarioAdmin", true))
            .andExpect(status().isOk())
            .andExpect(view().name("correntistas/list"))
            .andExpect(model().attributeExists("correntistas"));
    }

    @Test
    void cadastroUsaPrg() throws Exception {
        mockMvc.perform(post("/correntistas/save")
                .sessionAttr("usuarioId", 999L)
                .sessionAttr("usuarioAdmin", true)
                .param("nome", "Maria")
                .param("login", "maria-stage1")
                .param("senha", "123456"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/correntistas"));

        assertThat(correntistaRepository.existsByLogin("maria-stage1")).isTrue();
    }
}
