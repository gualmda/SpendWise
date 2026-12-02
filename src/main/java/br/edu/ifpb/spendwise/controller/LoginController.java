package br.edu.ifpb.spendwise.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class LoginController {
    @GetMapping("/")
    public String inicio() { return "home"; }

    @GetMapping("/login")
    public ModelAndView login(@RequestParam(required = false) String erro,
                              @RequestParam(required = false) String logout) {
        ModelAndView mv = new ModelAndView("login");
        if (erro != null) mv.addObject("erro", "Login ou senha inválidos, ou acesso bloqueado.");
        if (logout != null) mv.addObject("mensagem", "Você saiu da sua conta.");
        return mv;
    }

    @GetMapping("/acesso-negado")
    public String acessoNegado() { return "error/403"; }
}
