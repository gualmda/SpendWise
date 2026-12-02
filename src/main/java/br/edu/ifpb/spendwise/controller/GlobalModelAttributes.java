package br.edu.ifpb.spendwise.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.service.UsuarioAtualService;

@ControllerAdvice
public class GlobalModelAttributes {
    private final UsuarioAtualService usuarioAtual;
    public GlobalModelAttributes(UsuarioAtualService usuarioAtual) { this.usuarioAtual = usuarioAtual; }

    @ModelAttribute
    public void adicionarContexto(Authentication auth, Model model, HttpServletRequest request) {
        // Evita que um usuário recém-bloqueado cause erro recursivo na página 403.
        if (request.getRequestURI().endsWith("/acesso-negado") || request.getRequestURI().endsWith("/login")) return;
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails)) return;
        Correntista usuario = usuarioAtual.buscar(auth);
        model.addAttribute("usuarioNome", usuario.getNome());
        model.addAttribute("usuarioAdmin", usuario.isAdmin());
    }
}
