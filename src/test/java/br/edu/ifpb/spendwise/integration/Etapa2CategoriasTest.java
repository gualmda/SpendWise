package br.edu.ifpb.spendwise.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import br.edu.ifpb.spendwise.repository.CategoriaRepository;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:categoriasStage2;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class Etapa2CategoriasTest {
    @Autowired MockMvc mvc;
    @Autowired CategoriaRepository categorias;
    @Test void adminCadastraEDesativaSemExcluirCategoria() throws Exception {
        mvc.perform(post("/categorias/save").with(user("admin").roles("ADMIN")).with(csrf())
                .param("nome","Nova categoria").param("natureza","SAIDA").param("ordem","21"))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/categorias"));
        var c=categorias.findAll().stream().filter(x->"Nova categoria".equals(x.getNome())).findFirst().orElseThrow();
        mvc.perform(post("/categorias/desativar/{id}",c.getId()).with(user("admin").roles("ADMIN")).with(csrf()))
            .andExpect(status().is3xxRedirection());
        assertThat(categorias.findById(c.getId()).orElseThrow().isAtiva()).isFalse();
    }
}
