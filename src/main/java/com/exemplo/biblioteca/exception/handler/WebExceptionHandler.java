package com.exemplo.biblioteca.exception.handler;

import com.exemplo.biblioteca.exception.BusinessException;
import com.exemplo.biblioteca.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@ControllerAdvice(basePackages = "com.exemplo.biblioteca.controller.web")
public class WebExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException ex, Model model) {
        log.warn("Web 404: {}", ex.getMessage());
        model.addAttribute("status", 404);
        model.addAttribute("error", "Não Encontrado");
        model.addAttribute("message", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(BusinessException ex, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        log.warn("Web Business Error: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/");
    }

    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex, Model model) {
        log.error("Web 500: ", ex);
        model.addAttribute("status", 500);
        model.addAttribute("error", "Erro Interno");
        model.addAttribute("message", "Ocorreu um erro inesperado no servidor.");
        return "error";
    }
}
