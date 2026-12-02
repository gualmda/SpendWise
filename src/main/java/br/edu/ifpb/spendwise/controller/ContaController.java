package br.edu.ifpb.spendwise.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
import br.edu.ifpb.spendwise.model.Conta;
import br.edu.ifpb.spendwise.model.TipoConta;
import br.edu.ifpb.spendwise.service.ContaService;
import br.edu.ifpb.spendwise.service.CorrentistaService;
import br.edu.ifpb.spendwise.service.UsuarioAtualService;

@Controller
@RequestMapping("/contas")
public class ContaController {
    private final ContaService contas;
    private final CorrentistaService correntistas;
    private final UsuarioAtualService usuarioAtual;
    public ContaController(ContaService contas, CorrentistaService correntistas, UsuarioAtualService usuarioAtual) {
        this.contas=contas; this.correntistas=correntistas; this.usuarioAtual=usuarioAtual;
    }
    @GetMapping
    public ModelAndView listar(Authentication auth, @PageableDefault(size=10) Pageable pageable) {
        var pagina = contas.listar(usuarioAtual.id(auth), usuarioAtual.admin(auth), pageable);
        ModelAndView mv = new ModelAndView("contas/list");
        mv.addObject("contas", pagina.getContent());
        mv.addObject("pagina", pagina);
        return mv;
    }
    @GetMapping("/form")
    public ModelAndView formulario(Authentication auth) { return formulario(new Conta(), null, false, auth); }
    @GetMapping("/edit/{id}")
    public ModelAndView editar(@PathVariable Long id, Authentication auth) {
        Conta conta = contas.buscar(id);
        return formulario(conta, conta.getCorrentista().getId(), true, auth);
    }
    @PostMapping("/save")
    public ModelAndView salvar(@Valid @ModelAttribute("conta") Conta conta, BindingResult result,
                              @RequestParam(required=false) Long correntistaId, Authentication auth, RedirectAttributes flash) {
        validarDia(conta, result);
        if (result.hasErrors()) return comErros(formulario(conta, correntistaId, false, auth),result);
        try { contas.criar(conta, correntistaId, usuarioAtual.id(auth), usuarioAtual.admin(auth)); }
        catch (IllegalArgumentException e) { result.reject("cadastro", e.getMessage()); return comErros(formulario(conta, correntistaId, false, auth),result); }
        flash.addFlashAttribute("mensagem", "Conta cadastrada com sucesso.");
        return new ModelAndView("redirect:/contas");
    }
    @PostMapping("/update")
    public ModelAndView atualizar(@Valid @ModelAttribute("conta") Conta conta, BindingResult result,
                                  @RequestParam(required=false) Long correntistaId, Authentication auth, RedirectAttributes flash) {
        validarDia(conta, result);
        if (result.hasErrors()) return comErros(formulario(conta, correntistaId, true, auth),result);
        if (correntistaId == null) {
            result.reject("proprietario", "Selecione o proprietário da conta");
            return comErros(formulario(conta, correntistaId, true, auth),result);
        }
        contas.atualizarAdministrativamente(conta, correntistaId);
        flash.addFlashAttribute("mensagem", "Conta atualizada com sucesso.");
        return new ModelAndView("redirect:/contas");
    }
    @PostMapping("/delete/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes flash) {
        contas.excluirAdministrativamente(id);
        flash.addFlashAttribute("mensagem", "Conta e suas transações excluídas.");
        return "redirect:/contas";
    }
    private ModelAndView comErros(ModelAndView mv, BindingResult result) {
        mv.addObject(BindingResult.MODEL_KEY_PREFIX+"conta",result);
        return mv;
    }
    private void validarDia(Conta conta, BindingResult result) {
        if (conta.getTipo() == TipoConta.CARTAO && (conta.getDiaFechamento() == null
            || conta.getDiaFechamento() < 1 || conta.getDiaFechamento() > 31)) {
            result.rejectValue("diaFechamento", "invalido", "Cartão exige dia de fechamento entre 1 e 31");
        }
    }
    private ModelAndView formulario(Conta conta, Long correntistaId, boolean edicao, Authentication auth) {
        ModelAndView mv = new ModelAndView("contas/form");
        boolean admin=usuarioAtual.admin(auth);
        mv.addObject("conta", conta);
        mv.addObject("tipos", TipoConta.values());
        mv.addObject("correntistaId", correntistaId);
        mv.addObject("admin", admin);
        mv.addObject("edicao", edicao);
        if (admin) mv.addObject("correntistas", correntistas.listarTodos());
        else mv.addObject("usuario", correntistas.buscar(usuarioAtual.id(auth)));
        return mv;
    }
}
