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
import br.edu.ifpb.spendwise.model.Categoria;
import br.edu.ifpb.spendwise.model.Natureza;
import br.edu.ifpb.spendwise.service.CategoriaService;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {
    private final CategoriaService service;
    public CategoriaController(CategoriaService service) { this.service = service; }
    @GetMapping
    public ModelAndView listar(@PageableDefault(size=10) Pageable pageable) {
        var pagina = service.listar(pageable);
        ModelAndView mv = new ModelAndView("categorias/list");
        mv.addObject("categorias", pagina.getContent());
        mv.addObject("pagina", pagina);
        return mv;
    }
    @GetMapping("/form")
    public ModelAndView formulario() { return formulario(new Categoria(), false); }
    @GetMapping("/edit/{id}")
    public ModelAndView editar(@PathVariable Long id) { return formulario(service.buscar(id), true); }
    @PostMapping("/save")
    public ModelAndView salvar(@Valid @ModelAttribute("categoria") Categoria dados,
                               BindingResult result, RedirectAttributes flash) {
        if (result.hasErrors()) return comErros(formulario(dados, false),result);
        service.salvar(dados);
        flash.addFlashAttribute("mensagem", "Categoria cadastrada.");
        return new ModelAndView("redirect:/categorias");
    }
    @PostMapping("/update")
    public ModelAndView atualizar(@Valid @ModelAttribute("categoria") Categoria dados,
                                  BindingResult result, RedirectAttributes flash) {
        if (result.hasErrors()) return comErros(formulario(dados, true),result);
        service.atualizar(dados);
        flash.addFlashAttribute("mensagem", "Categoria atualizada.");
        return new ModelAndView("redirect:/categorias");
    }
    @PostMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes flash) {
        service.desativar(id);
        flash.addFlashAttribute("mensagem", "Categoria desativada; seu histórico foi preservado.");
        return "redirect:/categorias";
    }
    private ModelAndView comErros(ModelAndView mv, BindingResult result) {
        mv.addObject(BindingResult.MODEL_KEY_PREFIX+"categoria",result);
        return mv;
    }
    private ModelAndView formulario(Categoria dados, boolean edicao) {
        ModelAndView mv = new ModelAndView("categorias/form");
        mv.addObject("categoria", dados);
        mv.addObject("naturezas", Natureza.values());
        mv.addObject("edicao", edicao);
        return mv;
    }
}
