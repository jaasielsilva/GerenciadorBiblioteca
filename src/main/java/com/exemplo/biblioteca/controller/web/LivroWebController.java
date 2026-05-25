package com.exemplo.biblioteca.controller.web;

import com.exemplo.biblioteca.exception.BusinessException;
import com.exemplo.biblioteca.model.dto.LivroRequestDTO;
import com.exemplo.biblioteca.model.dto.LivroResponseDTO;
import com.exemplo.biblioteca.service.AutorService;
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
@RequestMapping("/livros")
public class LivroWebController {

    private final LivroService livroService;
    private final AutorService autorService; // Para listar autores no select do form

    // GET /livros — Listar todos
    @GetMapping
    public String listar(@RequestParam(required = false) Long autorId, Model model) {
        model.addAttribute("livros", livroService.listarTodos(autorId));
        return "livro/lista";
    }

    // GET /livros/novo — Formulário de cadastro
    @GetMapping("/novo")
    public String formNovo(Model model) {
        if (!model.containsAttribute("livro")) {
            model.addAttribute("livro", new LivroRequestDTO());
        }
        model.addAttribute("autores", autorService.listarTodos());
        return "livro/form";
    }

    // POST /livros — Salvar cadastro
    @PostMapping
    public String salvar(@Valid @ModelAttribute("livro") LivroRequestDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("autores", autorService.listarTodos());
            return "livro/form";
        }

        try {
            livroService.cadastrar(dto);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Livro cadastrado com sucesso!");
            return "redirect:/livros";
        } catch (BusinessException e) {
            log.warn("Erro ao salvar livro via Web: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensagemErro", e.getMessage());
            redirectAttributes.addFlashAttribute("livro", dto);
            return "redirect:/livros/novo";
        }
    }

    // GET /livros/{id} — Detalhes
    @GetMapping("/{id}")
    public String detalhes(@PathVariable Long id, Model model) {
        model.addAttribute("livro", livroService.buscarPorId(id));
        return "livro/detalhes";
    }

    // GET /livros/{id}/editar — Formulário de edição
    @GetMapping("/{id}/editar")
    public String formEditar(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("livro")) {
            LivroResponseDTO livro = livroService.buscarPorId(id);

            // Converter ResponseDTO → RequestDTO para preencher o form
            LivroRequestDTO dto = LivroRequestDTO.builder()
                    .titulo(livro.getTitulo())
                    .isbn(livro.getIsbn())
                    .anoPublicacao(livro.getAnoPublicacao())
                    .autorId(livro.getAutor().getId())
                    .build();

            model.addAttribute("livro", dto);
        }

        model.addAttribute("autores", autorService.listarTodos());
        model.addAttribute("id", id);
        return "livro/form";
    }

    // POST /livros/{id} — Atualizar (usando POST para simplificar, ou @PutMapping
    // se configurar)
    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
            @Valid @ModelAttribute("livro") LivroRequestDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("autores", autorService.listarTodos());
            model.addAttribute("id", id);
            return "livro/form";
        }

        try {
            livroService.atualizar(id, dto);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Livro atualizado com sucesso!");
            return "redirect:/livros";
        } catch (BusinessException e) {
            log.warn("Erro ao atualizar livro via Web: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensagemErro", e.getMessage());
            redirectAttributes.addFlashAttribute("livro", dto);
            return "redirect:/livros/" + id + "/editar";
        }
    }

    // GET /livros/{id}/deletar — Deletar
    @GetMapping("/{id}/deletar")
    public String deletar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            livroService.deletar(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Livro deletado com sucesso!");
        } catch (BusinessException e) {
            log.warn("Erro ao deletar livro via Web: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensagemErro", e.getMessage());
        }
        return "redirect:/livros";
    }
}