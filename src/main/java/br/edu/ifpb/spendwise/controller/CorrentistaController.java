package br.edu.ifpb.spendwise.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import br.edu.ifpb.spendwise.model.Correntista;
import br.edu.ifpb.spendwise.service.CorrentistaService;

@Controller
@RequestMapping("/correntistas")
public class CorrentistaController {
    private final CorrentistaService service;
    public CorrentistaController(CorrentistaService service) { this.service = service; }
    @GetMapping
    public ModelAndView listar(@PageableDefault(size=10) Pageable pageable) {
        ModelAndView mv = new ModelAndView("correntistas/list");
        var pagina = service.listar(pageable);
        mv.addObject("correntistas", pagina.getContent());
        mv.addObject("pagina", pagina);
        return mv;
    }
    @GetMapping("/form")
    public ModelAndView formulario() { return formulario(new Correntista(), false); }
    @GetMapping("/edit/{id}")
    public ModelAndView editar(@PathVariable Long id) {
        Correntista usuario = service.buscar(id);
        Correntista dados = new Correntista();
        dados.setId(id); dados.setNome(usuario.getNome()); dados.setLogin(usuario.getLogin());
        return formulario(dados, true);
    }
    @PostMapping("/save")
    public ModelAndView salvar(@Valid @ModelAttribute("correntista") Correntista dados,
                               BindingResult result, RedirectAttributes flash) {
        if (result.hasErrors()) return comErros(formulario(dados, false),result);
        try { service.salvar(dados); }
        catch (IllegalArgumentException e) { result.reject("cadastro", e.getMessage()); return comErros(formulario(dados, false),result); }
        flash.addFlashAttribute("mensagem", "Correntista cadastrado com sucesso.");
        return new ModelAndView("redirect:/correntistas");
    }
    @PostMapping("/update")
    public ModelAndView atualizar(@Valid @ModelAttribute("correntista") Correntista dados,
                                  BindingResult result, RedirectAttributes flash) {
        if (dados.getId() == null) {
            result.reject("id.obrigatorio", "Não foi possível identificar o correntista para edição.");
            return comErros(formulario(dados, true), result);
        }
        if (result.hasErrors()) return comErros(formulario(dados, true),result);
        try { service.atualizar(dados); }
        catch (IllegalArgumentException e) { result.reject("atualizacao", e.getMessage()); return comErros(formulario(dados, true),result); }
        flash.addFlashAttribute("mensagem", "Correntista atualizado.");
        return new ModelAndView("redirect:/correntistas");
    }
    @PostMapping("/bloquear/{id}")
    public String bloquear(@PathVariable Long id, RedirectAttributes flash) {
        service.bloquear(id);
        flash.addFlashAttribute("mensagem", "Correntista bloqueado.");
        return "redirect:/correntistas";
    }
    @PostMapping("/delete/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes flash) {
        service.excluir(id);
        flash.addFlashAttribute("mensagem", "Correntista excluído.");
        return "redirect:/correntistas";
    }
    private ModelAndView comErros(ModelAndView mv, BindingResult result) {
        mv.addObject(BindingResult.MODEL_KEY_PREFIX+"correntista",result);
        return mv;
    }
    private ModelAndView formulario(Correntista dados, boolean edicao) {
        ModelAndView mv = new ModelAndView("correntistas/form");
        mv.addObject("correntista", dados);
        mv.addObject("edicao", edicao);
        return mv;
    }
}
