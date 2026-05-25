package com.exemplo.biblioteca.controller.web;

import com.exemplo.biblioteca.exception.BusinessException;
import com.exemplo.biblioteca.model.dto.AutorRequestDTO;
import com.exemplo.biblioteca.model.dto.AutorResponseDTO;
import com.exemplo.biblioteca.service.AutorService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Slf4j
@AllArgsConstructor
@Controller
@RequestMapping("/autores")
public class AutorWebController {

    private final AutorService autorService;

    // GET /autores — Listar todos
    @GetMapping
    public String listarTodos(Model model) {
        List<AutorResponseDTO> autores = autorService.listarTodos();
        model.addAttribute("autores", autores);
        return "autor/lista";
    }

    // GET /autores/novo — Formulário de cadastro
    @GetMapping("/novo")
    public String formNovo(Model model) {
        if (!model.containsAttribute("autor")) {
            model.addAttribute("autor", new AutorRequestDTO());
        }
        return "autor/form";
    }

    // POST /autores — Salvar cadastro
    @PostMapping
    public String salvar(@Valid @ModelAttribute("autor") AutorRequestDTO dto,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "autor/form";
        }

        try {
            autorService.cadastrar(dto);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Autor cadastrado com sucesso!");
            return "redirect:/autores";
        } catch (BusinessException e) {
            log.warn("Erro ao salvar autor via Web: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensagemErro", e.getMessage());
            redirectAttributes.addFlashAttribute("autor", dto);
            return "redirect:/autores/novo";
        }
    }

    // GET /autores/{id} — Detalhes
    @GetMapping("/{id}")
    public String detalhes(@PathVariable Long id, Model model) {
        AutorResponseDTO autor = autorService.buscarPorId(id);
        model.addAttribute("autor", autor);
        return "autor/detalhes";
    }

    // GET /autores/{id}/editar — Formulário de edição
    @GetMapping("/{id}/editar")
    public String formEditar(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("autor")) {
            AutorResponseDTO autor = autorService.buscarPorId(id);
            AutorRequestDTO dto = AutorRequestDTO.builder()
                    .nome(autor.getNome())
                    .nacionalidade(autor.getNacionalidade())
                    .dataNascimento(autor.getDataNascimento())
                    .build();
            model.addAttribute("autor", dto);
        }
        model.addAttribute("id", id);
        return "autor/form";
    }

    // POST /autores/{id} — Atualizar
    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
            @Valid @ModelAttribute("autor") AutorRequestDTO dto,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "autor/form";
        }

        try {
            autorService.atualizar(id, dto);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Autor atualizado com sucesso!");
            return "redirect:/autores";
        } catch (BusinessException e) {
            log.warn("Erro ao atualizar autor via Web: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensagemErro", e.getMessage());
            redirectAttributes.addFlashAttribute("autor", dto);
            return "redirect:/autores/" + id + "/editar";
        }
    }

    // GET /autores/{id}/deletar — Excluir
    @GetMapping("/{id}/deletar")
    public String deletar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            autorService.deletar(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Autor excluído com sucesso!");
        } catch (BusinessException e) {
            log.warn("Erro ao excluir autor via Web: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensagemErro", e.getMessage());
        }
        return "redirect:/autores";
    }
}