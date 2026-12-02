package br.edu.ifpb.spendwise.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:securityStage2;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class Etapa2SecurityTest {
    @Autowired MockMvc mvc;
    @Autowired CorrentistaRepository correntistas;
    @Autowired PasswordEncoder encoder;

    @Test void loginUsaSpringSecurityComBCrypt() throws Exception {
        Correntista admin=correntistas.findByLogin("admin").orElseThrow();
        assertThat(encoder.matches("admin123",admin.getSenha())).isTrue();
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/login"))
            .andExpect(content().string(containsString("name=\"_csrf\"")));
        mvc.perform(post("/login").with(csrf()).param("login","admin").param("senha","admin123"))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
    }
    @Test void bloqueadoNaoConsegueEntrar() throws Exception {
        Correntista c=new Correntista();c.setNome("Bloqueado");c.setLogin("bloq-stg2");
        c.setSenha(encoder.encode("senha123"));c.setAdmin(false);c.setBloqueado(true);
        correntistas.save(c);
        mvc.perform(post("/login").with(csrf()).param("login","bloq-stg2").param("senha","senha123"))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?erro"));
    }
    @Test void usuariosComunsNaoAcessamAdministracao() throws Exception {
        mvc.perform(get("/categorias").with(user("usuario-comum").roles("CORRENTISTA"))).andExpect(status().isForbidden());
        mvc.perform(get("/correntistas").with(user("usuario-comum").roles("CORRENTISTA"))).andExpect(status().isForbidden());
        mvc.perform(get("/categorias").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    }
}
