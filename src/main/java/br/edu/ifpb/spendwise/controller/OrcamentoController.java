package br.edu.ifpb.spendwise.controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import br.edu.ifpb.spendwise.service.OrcamentoService;
import br.edu.ifpb.spendwise.service.UsuarioAtualService;

@Controller
@RequestMapping("/orcamento")
public class OrcamentoController {
    private final OrcamentoService orcamento;
    private final UsuarioAtualService usuario;
    public OrcamentoController(OrcamentoService orcamento, UsuarioAtualService usuario) {
        this.orcamento=orcamento; this.usuario=usuario;
    }
    @GetMapping
    public ModelAndView anual(@RequestParam(required=false) Integer ano, Authentication auth) {
        int anoEscolhido=ano==null ? LocalDate.now().getYear() : ano;
        ModelAndView mv=new ModelAndView("orcamento/anual");
        mv.addObject("ano",anoEscolhido);
        mv.addObject("nomesMeses",List.of("Jan","Fev","Mar","Abr","Mai","Jun","Jul","Ago","Set","Out","Nov","Dez"));
        try { mv.addObject("linhas",orcamento.gerar(usuario.id(auth),anoEscolhido)); }
        catch (IllegalArgumentException e) { mv.addObject("erro",e.getMessage()); }
        return mv;
    }
}
