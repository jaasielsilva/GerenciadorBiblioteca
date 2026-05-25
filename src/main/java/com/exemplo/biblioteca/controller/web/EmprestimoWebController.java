package com.exemplo.biblioteca.controller.web;

import com.exemplo.biblioteca.exception.BusinessException;
import com.exemplo.biblioteca.model.dto.EmprestimoRequestDTO;
import com.exemplo.biblioteca.service.EmprestimoService;
import com.exemplo.biblioteca.service.LivroService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Slf4j
@AllArgsConstructor
@Controller
@RequestMapping("/emprestimos")
public class EmprestimoWebController {

    private final EmprestimoService emprestimoService;
    private final LivroService livroService;

    // GET /emprestimos — Listar todos
    @GetMapping
    public String listar(@RequestParam(required = false) Boolean devolvido, Model model) {
        model.addAttribute("emprestimos", emprestimoService.listarTodos(devolvido));
        return "emprestimo/lista";
    }

    // GET /emprestimos/novo — Formulário de empréstimo
    @GetMapping("/novo")
    public String formNovo(Model model) {
        if (!model.containsAttribute("emprestimo")) {
            model.addAttribute("emprestimo", new EmprestimoRequestDTO());
        }
        model.addAttribute("livros", livroService.listarTodos(null)); // Lista livros disponíveis
        return "emprestimo/form";
    }

    // POST /emprestimos — Realizar empréstimo
    @PostMapping
    public String realizar(@Valid @ModelAttribute("emprestimo") EmprestimoRequestDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("livros", livroService.listarTodos(null));
            return "emprestimo/form";
        }

        try {
            emprestimoService.realizarEmprestimo(dto);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Empréstimo realizado com sucesso!");
            return "redirect:/emprestimos";
        } catch (BusinessException e) {
            log.warn("Erro ao realizar empréstimo via Web: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensagemErro", e.getMessage());
            redirectAttributes.addFlashAttribute("emprestimo", dto);
            return "redirect:/emprestimos/novo";
        }
    }

    // GET /emprestimos/{id}/devolucao — Registrar devolução
    @GetMapping("/{id}/devolucao")
    public String registrarDevolucao(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            emprestimoService.registrarDevolucao(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Devolução registrada com sucesso!");
        } catch (BusinessException e) {
            log.warn("Erro ao registrar devolução via Web: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensagemErro", e.getMessage());
        }
        return "redirect:/emprestimos";
    }
}