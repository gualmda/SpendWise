package br.edu.ifpb.spendwise.controller;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import br.edu.ifpb.spendwise.service.ContaService;
import br.edu.ifpb.spendwise.service.ExtratoService;
import br.edu.ifpb.spendwise.service.UsuarioAtualService;

@Controller
@RequestMapping("/extrato")
public class ExtratoController {
    private final ExtratoService extratos;
    private final ContaService contas;
    private final UsuarioAtualService usuario;
    public ExtratoController(ExtratoService extratos, ContaService contas, UsuarioAtualService usuario) {
        this.extratos=extratos; this.contas=contas; this.usuario=usuario;
    }
    @GetMapping("/{contaId}")
    public ModelAndView consultar(@PathVariable Long contaId,
          @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dataInicial,
          @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dataFinal,
          @PageableDefault(size=10) Pageable pageable, Authentication auth) {
        ModelAndView mv=new ModelAndView("extrato/list");
        mv.addObject("conta", contas.buscarAcessivel(contaId, usuario.id(auth), usuario.admin(auth)));
        LocalDate inicioExibido = dataInicial, fimExibido = dataFinal;
        if (dataInicial==null && dataFinal==null) {
            LocalDate hoje=LocalDate.now();
            inicioExibido=hoje.with(TemporalAdjusters.firstDayOfMonth());
            fimExibido=hoje.with(TemporalAdjusters.lastDayOfMonth());
        }
        mv.addObject("dataInicial", inicioExibido);
        mv.addObject("dataFinal", fimExibido);
        try {
            var pagina=extratos.consultar(contaId,dataInicial,dataFinal,pageable,usuario.id(auth),usuario.admin(auth));
            mv.addObject("pagina",pagina);
            mv.addObject("transacoes",pagina.getContent());
        } catch (IllegalArgumentException e) { mv.addObject("erro",e.getMessage()); }
        return mv;
    }
}
