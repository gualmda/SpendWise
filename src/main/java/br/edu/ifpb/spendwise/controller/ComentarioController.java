package br.edu.ifpb.spendwise.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import br.edu.ifpb.spendwise.model.Comentario;
import br.edu.ifpb.spendwise.model.Transacao;
import br.edu.ifpb.spendwise.service.ComentarioService;
import br.edu.ifpb.spendwise.service.TransacaoService;
import br.edu.ifpb.spendwise.service.UsuarioAtualService;

@Controller
@RequestMapping("/comentarios")
public class ComentarioController {
    private final ComentarioService comentarios;
    private final TransacaoService transacoes;
    private final UsuarioAtualService usuario;
    public ComentarioController(ComentarioService comentarios, TransacaoService transacoes, UsuarioAtualService usuario) {
        this.comentarios=comentarios; this.transacoes=transacoes; this.usuario=usuario;
    }
    @GetMapping("/form/{transacaoId}")
    public ModelAndView formulario(@PathVariable Long transacaoId, Authentication auth) {
        Transacao t=transacoes.buscarAcessivel(transacaoId,usuario.id(auth),usuario.admin(auth));
        if (t.getComentario()!=null) return new ModelAndView("redirect:/comentarios/edit/"+t.getComentario().getId());
        return formulario(new Comentario(),t,false,null);
    }
    @GetMapping("/edit/{id}")
    public ModelAndView editar(@PathVariable Long id, Authentication auth) {
        Comentario c=comentarios.buscarAcessivel(id,usuario.id(auth),usuario.admin(auth));
        return formulario(c,c.getTransacao(),true,null);
    }
    @PostMapping("/save")
    public ModelAndView salvar(@Valid @ModelAttribute("comentario") Comentario c, BindingResult result,
                       @RequestParam Long transacaoId, Authentication auth, RedirectAttributes flash) {
        Transacao t=transacoes.buscarAcessivel(transacaoId,usuario.id(auth),usuario.admin(auth));
        if (result.hasErrors()) return formulario(c,t,false,result);
        try { comentarios.criar(transacaoId,c,usuario.id(auth),usuario.admin(auth)); }
        catch (IllegalArgumentException e) { result.reject("cadastro",e.getMessage());return formulario(c,t,false,result); }
        flash.addFlashAttribute("mensagem","Comentário adicionado.");
        return new ModelAndView("redirect:/contas");
    }
    @PostMapping("/update")
    public ModelAndView atualizar(@Valid @ModelAttribute("comentario") Comentario c, BindingResult result,
                        Authentication auth,RedirectAttributes flash) {
        Comentario anterior=comentarios.buscarAcessivel(c.getId(),usuario.id(auth),usuario.admin(auth));
        if (result.hasErrors()) return formulario(c,anterior.getTransacao(),true,result);
        comentarios.atualizar(c,usuario.id(auth),usuario.admin(auth));
        flash.addFlashAttribute("mensagem","Comentário atualizado.");
        return new ModelAndView("redirect:/contas");
    }
    @PostMapping("/delete/{id}")
    public String excluir(@PathVariable Long id, Authentication auth, RedirectAttributes flash) {
        comentarios.excluir(id,usuario.id(auth),usuario.admin(auth));
        flash.addFlashAttribute("mensagem","Comentário excluído.");
        return "redirect:/contas";
    }
    private ModelAndView formulario(Comentario c,Transacao t,boolean edicao,BindingResult result) {
        ModelAndView mv=new ModelAndView("comentarios/form");
        mv.addObject("comentario",c);
        if (result!=null) mv.addObject(BindingResult.MODEL_KEY_PREFIX+"comentario",result);
        mv.addObject("transacao",t); mv.addObject("transacaoId",t.getId());mv.addObject("edicao",edicao);
        return mv;
    }
}
