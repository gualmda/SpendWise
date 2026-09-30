package br.edu.ifpb.spendwise.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.ifpb.spendwise.repository.CategoriaRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:stage1scope;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class Stage1ScopeTest {

    @Autowired MockMvc mockMvc;
    @Autowired CategoriaRepository categoriaRepository;

    @Test
    void categoriasObrigatoriasSaoInicializadas() {
        assertThat(categoriaRepository.count()).isEqualTo(22);
    }

    @Test
    void recursosDaEtapaDoisNaoPossuemRotas() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isNotFound());
        mockMvc.perform(get("/categorias")).andExpect(status().isNotFound());
        mockMvc.perform(get("/extrato/1")).andExpect(status().isNotFound());
        mockMvc.perform(get("/orcamento")).andExpect(status().isNotFound());
    }

    @Test
    void classesExclusivasDaEtapaDoisNaoExistem() {
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("br.edu.ifpb.spendwise.config.SecurityConfig"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("br.edu.ifpb.spendwise.controller.ExtratoController"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("br.edu.ifpb.spendwise.controller.OrcamentoController"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("br.edu.ifpb.spendwise.controller.CategoriaController"));
    }

    @Test
    void headerUsaTailwindESomenteNavegacaoDaEtapaUm() throws IOException {
        ClassPathResource resource = new ClassPathResource("templates/fragments/header.html");
        String html = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(html).contains("cdn.tailwindcss.com");
        assertThat(html).contains("/correntistas", "/contas");
        assertThat(html).doesNotContain("bootstrap", "/login", "/categorias", "/extrato", "/orcamento", "logout");
    }
}
