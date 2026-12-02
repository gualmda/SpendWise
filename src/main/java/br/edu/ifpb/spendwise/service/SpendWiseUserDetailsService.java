package br.edu.ifpb.spendwise.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;

@Service
public class SpendWiseUserDetailsService implements UserDetailsService {
    private final CorrentistaRepository correntistas;

    public SpendWiseUserDetailsService(CorrentistaRepository correntistas) {
        this.correntistas = correntistas;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Correntista usuario = correntistas.findByLogin(login)
            .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
        return User.withUsername(usuario.getLogin())
            .password(usuario.getSenha())
            .roles(usuario.isAdmin() ? "ADMIN" : "CORRENTISTA")
            .disabled(usuario.isBloqueado())
            .build();
    }
}
