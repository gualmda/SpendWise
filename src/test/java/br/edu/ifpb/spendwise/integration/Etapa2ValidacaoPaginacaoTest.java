package br.edu.ifpb.spendwise.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;
import br.edu.ifpb.spendwise.repository.CategoriaRepository;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:validacaoStage2;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class Etapa2ValidacaoPaginacaoTest {
    @Autowired MockMvc mvc;
    @Autowired CategoriaRepository categorias;

    @Test void formCategoriaRejeitaNomeVazioEOrdemInvalida() throws Exception {
        mvc.perform(post("/categorias/save").with(user("admin").roles("ADMIN")).with(csrf())
            .param("nome","").param("natureza","SAIDA").param("ordem","0"))
            .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("categoria","nome","ordem"));
    }
    @Test void paginaConsultaSomenteDezCategorias() {
        assertThat(categorias.findAllByOrderByNaturezaAscOrdemAsc(PageRequest.of(0,10)).getContent()).hasSize(10);
    }
}
