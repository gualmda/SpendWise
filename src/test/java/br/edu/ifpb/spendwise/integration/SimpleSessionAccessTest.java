package br.edu.ifpb.spendwise.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import br.edu.ifpb.spendwise.model.Conta;
import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.model.TipoConta;
import br.edu.ifpb.spendwise.repository.ContaRepository;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:simple-session-access;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class SimpleSessionAccessTest {

    @Autowired MockMvc mockMvc;
    @Autowired CorrentistaRepository correntistaRepository;
    @Autowired ContaRepository contaRepository;

    private Correntista ana;
    private Correntista bruno;

    @BeforeEach
    void preparar() {
        ana = salvarUsuario("Ana", "ana-login", "123");
        bruno = salvarUsuario("Bruno", "bruno-login", "123");
        salvarConta("Conta da Ana", ana);
        salvarConta("Conta do Bruno", bruno);
    }

    @Test
    void correntistaNaoAcessaAdministracaoDeCorrentistas() throws Exception {
        mockMvc.perform(get("/correntistas").session(sessao(ana, false)))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contas"));
    }

    @Test
    void correntistaVeSomenteAsPropriasContas() throws Exception {
        mockMvc.perform(get("/contas").session(sessao(ana, false)))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Conta da Ana")))
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Conta do Bruno"))));
    }

    @Test
    void adminVeTodasAsContas() throws Exception {
        Correntista admin = correntistaRepository.findByLogin("admin").orElseThrow();
        mockMvc.perform(get("/contas").session(sessao(admin, true)))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Conta da Ana")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Conta do Bruno")));
    }

    @Test
    void correntistaCriaContaSempreParaSiMesmo() throws Exception {
        mockMvc.perform(post("/contas/save")
                .session(sessao(ana, false))
                .param("numero", "9000-1")
                .param("descricao", "Conta nova Ana")
                .param("tipo", "CORRENTE")
                .param("correntistaId", bruno.getId().toString()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contas"));

        Conta criada = contaRepository.findAll().stream()
            .filter(c -> c.getDescricao().equals("Conta nova Ana"))
            .findFirst().orElseThrow();
        assertThat(criada.getCorrentista().getId()).isEqualTo(ana.getId());
    }

    private Correntista salvarUsuario(String nome, String login, String senha) {
        return correntistaRepository.findByLogin(login).orElseGet(() -> {
            Correntista c = new Correntista();
            c.setNome(nome);
            c.setLogin(login);
            c.setSenha(senha);
            c.setAdmin(false);
            return correntistaRepository.save(c);
        });
    }

    private void salvarConta(String descricao, Correntista dono) {
        if (contaRepository.findAll().stream().noneMatch(c -> descricao.equals(c.getDescricao()))) {
            Conta conta = new Conta();
            conta.setNumero("1-" + dono.getId());
            conta.setDescricao(descricao);
            conta.setTipo(TipoConta.CORRENTE);
            conta.setCorrentista(dono);
            contaRepository.save(conta);
        }
    }

    private MockHttpSession sessao(Correntista usuario, boolean admin) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("usuarioId", usuario.getId());
        session.setAttribute("usuarioNome", usuario.getNome());
        session.setAttribute("usuarioAdmin", admin);
        return session;
    }
}
