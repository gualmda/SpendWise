package br.edu.ifpb.spendwise.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:edicaoCorrentista;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class EdicaoCorrentistaTest {
    @Autowired MockMvc mvc;
    @Autowired CorrentistaRepository repo;
    @Autowired PasswordEncoder encoder;

    @Test
    void formularioDeEdicaoEnviaIdEPermiteAtualizarCorrentista() throws Exception {
        Correntista correntista = new Correntista();
        correntista.setNome("Nome antigo");
        correntista.setLogin("teste-" + UUID.randomUUID());
        correntista.setSenha(encoder.encode("senhaantiga"));
        correntista.setAdmin(false);
        correntista.setBloqueado(false);
        correntista = repo.saveAndFlush(correntista);
        Long id = correntista.getId();

        mvc.perform(get("/correntistas/edit/{id}", id).with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("name=\"id\"")))
            .andExpect(content().string(containsString("value=\"" + id + "\"")));

        mvc.perform(post("/correntistas/update")
            .with(user("admin").roles("ADMIN")).with(csrf())
            .param("id", id.toString())
            .param("nome", "Nome atualizado")
            .param("login", correntista.getLogin())
            .param("senha", "novasenha123"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/correntistas"));

        Correntista atualizado = repo.findById(id).orElseThrow();
        assertThat(atualizado.getNome()).isEqualTo("Nome atualizado");
        assertThat(encoder.matches("novasenha123", atualizado.getSenha())).isTrue();
    }

    @Test
    void postSemIdMostraErroEmVezDeFalhaInterna() throws Exception {
        mvc.perform(post("/correntistas/update")
            .with(user("admin").roles("ADMIN")).with(csrf())
            .param("nome", "Nome qualquer")
            .param("login", "teste")
            .param("senha", "novasenha123"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Não foi possível identificar o correntista")));
    }
}
