package br.edu.ifpb.spendwise.controller;

import java.util.ArrayList;
import java.util.List;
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
import br.edu.ifpb.spendwise.model.Categoria;
import br.edu.ifpb.spendwise.model.Comentario;
import br.edu.ifpb.spendwise.model.Movimento;
import br.edu.ifpb.spendwise.model.Transacao;
import br.edu.ifpb.spendwise.service.CategoriaService;
import br.edu.ifpb.spendwise.service.ComentarioService;
import br.edu.ifpb.spendwise.service.ContaService;
import br.edu.ifpb.spendwise.service.TransacaoService;
import br.edu.ifpb.spendwise.service.UsuarioAtualService;

@Controller
@RequestMapping("/transacoes")
public class TransacaoController {
    private final TransacaoService transacoes;
    private final ContaService contas;
    private final CategoriaService categorias;
    private final ComentarioService comentarios;
    private final UsuarioAtualService usuario;
    public TransacaoController(TransacaoService transacoes, ContaService contas, CategoriaService categorias,
                               ComentarioService comentarios, UsuarioAtualService usuario) {
        this.transacoes=transacoes; this.contas=contas; this.categorias=categorias;
        this.comentarios=comentarios; this.usuario=usuario;
    }
    @GetMapping("/form/{contaId}")
    public ModelAndView formulario(@PathVariable Long contaId, Authentication auth) {
        contas.buscarAcessivel(contaId, usuario.id(auth), usuario.admin(auth));
        return formulario(new Transacao(), contaId, null, false, null, auth);
    }
    @GetMapping("/edit/{id}")
    public ModelAndView editar(@PathVariable Long id, Authentication auth) {
        Transacao t=transacoes.buscarAcessivel(id, usuario.id(auth), usuario.admin(auth));
        return formulario(t,t.getConta().getId(),t.getCategoria(),true,null,auth);
    }
    @PostMapping("/save")
    public ModelAndView salvar(@Valid @ModelAttribute("transacao") Transacao dados, BindingResult result,
             @RequestParam Long contaId, @RequestParam(required=false) Long categoriaId,
             @RequestParam(required=false) String comentarioTexto,
             RedirectAttributes flash, Authentication auth) {
        if (categoriaId == null) result.reject("categoria", "Selecione uma categoria");
        if (comentarioTexto != null && comentarioTexto.length()>1000) result.reject("comentario", "Comentário muito longo");
        if (result.hasErrors()) return formulario(dados,contaId,categoriaSelecionada(categoriaId),false,result,auth);
        try {
            Transacao t=transacoes.criar(dados,contaId,categoriaId,usuario.id(auth),usuario.admin(auth));
            if (comentarioTexto != null && !comentarioTexto.isBlank()) {
                Comentario novo=new Comentario(); novo.setTexto(comentarioTexto);
                comentarios.criar(t.getId(),novo,usuario.id(auth),usuario.admin(auth));
            }
        } catch (IllegalArgumentException e) {
            result.reject("cadastro",e.getMessage());
            return formulario(dados,contaId,categoriaSelecionada(categoriaId),false,result,auth);
        }
        flash.addFlashAttribute("mensagem", "Transação cadastrada com sucesso.");
        return new ModelAndView("redirect:/contas");
    }
    @PostMapping("/update")
    public ModelAndView atualizar(@Valid @ModelAttribute("transacao") Transacao dados, BindingResult result,
             @RequestParam Long contaId, @RequestParam(required=false) Long categoriaId,
             RedirectAttributes flash, Authentication auth) {
        if (categoriaId == null) result.reject("categoria", "Selecione uma categoria");
        if (result.hasErrors()) return formulario(dados,contaId,categoriaSelecionada(categoriaId),true,result,auth);
        try { transacoes.atualizar(dados,contaId,categoriaId,usuario.id(auth),usuario.admin(auth)); }
        catch (IllegalArgumentException e) { result.reject("atualizacao",e.getMessage());
            return formulario(dados,contaId,categoriaSelecionada(categoriaId),true,result,auth); }
        flash.addFlashAttribute("mensagem", "Transação atualizada com sucesso.");
        return new ModelAndView("redirect:/contas");
    }
    private Categoria categoriaSelecionada(Long id) {
        if (id==null) return null;
        try { return categorias.buscar(id); } catch (IllegalArgumentException e) { return null; }
    }
    private ModelAndView formulario(Transacao dados, Long contaId, Categoria categoriaAtual, boolean edicao,
                                   BindingResult result, Authentication auth) {
        ModelAndView mv=new ModelAndView("transacoes/form");
        mv.addObject("transacao",dados);
        if (result!=null) mv.addObject(BindingResult.MODEL_KEY_PREFIX+"transacao", result);
        mv.addObject("contaId",contaId);
        mv.addObject("edicao",edicao);
        mv.addObject("movimentos",Movimento.values());
        mv.addObject("contas",contas.listarParaFormulario(usuario.id(auth),usuario.admin(auth)));
        List<Categoria> opcoes=new ArrayList<>(categorias.listarAtivas());
        if (categoriaAtual!=null && !categoriaAtual.isAtiva()
                && opcoes.stream().noneMatch(c->c.getId().equals(categoriaAtual.getId()))) opcoes.add(categoriaAtual);
        mv.addObject("categorias",opcoes);
        mv.addObject("categoriaId",categoriaAtual==null?null:categoriaAtual.getId());
        return mv;
    }
}
