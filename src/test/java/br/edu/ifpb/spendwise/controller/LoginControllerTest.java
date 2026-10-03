package br.edu.ifpb.spendwise.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;

import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:login-stage1;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class LoginControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired CorrentistaRepository correntistaRepository;

    @Test
    void paginaDeLoginEhPublica() throws Exception {
        mockMvc.perform(get("/login"))
            .andExpect(status().isOk())
            .andExpect(view().name("login"));
    }

    @Test
    void raizSemSessaoVaiParaLoginEmVezDe404() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login"));
    }

    @Test
    void raizAutenticadaRenderizaHome() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("usuarioId", 1L);
        session.setAttribute("usuarioNome", "Gustavo");
        session.setAttribute("usuarioAdmin", false);

        mockMvc.perform(get("/").session(session))
            .andExpect(status().isOk())
            .andExpect(view().name("home"))
            .andExpect(model().attribute("usuarioNome", "Gustavo"))
            .andExpect(model().attribute("usuarioAdmin", false));
    }

    @Test
    void adminInicialEntraEVaiParaCorrentistas() throws Exception {
        mockMvc.perform(post("/login")
                .param("login", "admin")
                .param("senha", "admin123"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/correntistas"))
            .andExpect(request().sessionAttribute("usuarioAdmin", true));
    }

    @Test
    void correntistaEntraEVaiParaSuasContas() throws Exception {
        Correntista correntista = new Correntista();
        correntista.setNome("João");
        correntista.setLogin("joao-login");
        correntista.setSenha("123");
        correntista.setAdmin(false);
        correntistaRepository.save(correntista);

        mockMvc.perform(post("/login")
                .param("login", "joao-login")
                .param("senha", "123"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contas"))
            .andExpect(request().sessionAttribute("usuarioAdmin", false));
    }

    @Test
    void credenciaisInvalidasVoltamParaLoginComErro() throws Exception {
        mockMvc.perform(post("/login")
                .param("login", "admin")
                .param("senha", "errada"))
            .andExpect(status().isOk())
            .andExpect(view().name("login"))
            .andExpect(model().attributeExists("erro"));
    }

    @Test
    void rotaProtegidaSemSessaoRedirecionaParaLogin() throws Exception {
        mockMvc.perform(get("/contas"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login"));
    }
}
