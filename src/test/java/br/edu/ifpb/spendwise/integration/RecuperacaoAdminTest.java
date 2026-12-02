package br.edu.ifpb.spendwise.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:recuperacaoAdmin;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spendwise.admin.reset-password=novaSenha456"
})
class RecuperacaoAdminTest {

    @Autowired
    private CorrentistaRepository correntistas;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void redefinicaoExplicitaDaSenhaDoAdminPreservaConta() {
        Correntista admin = correntistas.findByLogin("admin").orElseThrow();
        assertThat(admin.isAdmin()).isTrue();
        assertThat(admin.isBloqueado()).isFalse();
        assertThat(passwordEncoder.matches("novaSenha456", admin.getSenha())).isTrue();
        assertThat(passwordEncoder.matches("admin123", admin.getSenha())).isFalse();
    }
}
