package br.edu.ifpb.spendwise.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.repository.CorrentistaRepository;

@Service
public class UsuarioAtualService {
    private final CorrentistaRepository correntistas;

    public UsuarioAtualService(CorrentistaRepository correntistas) {
        this.correntistas = correntistas;
    }

    public Correntista buscar(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Faça login para continuar");
        }
        Correntista usuario = correntistas.findByLogin(authentication.getName())
            .orElseThrow(() -> new AccessDeniedException("Usuário não encontrado"));
        if (usuario.isBloqueado()) {
            throw new AccessDeniedException("Usuário bloqueado");
        }
        return usuario;
    }

    public Long id(Authentication authentication) { return buscar(authentication).getId(); }
    public boolean admin(Authentication authentication) { return buscar(authentication).isAdmin(); }
}
