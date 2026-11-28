package com.carmenalto.sigmud.excepcion;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CredencialesInvalidasException.class)
    public String handleCredencialesInvalidas(CredencialesInvalidasException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        return "login";
    }

    @ExceptionHandler(CuentaBloqueadaException.class)
    public String handleCuentaBloqueada(CuentaBloqueadaException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        return "login";
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public String handleAccesoDenegado(AccesoDenegadoException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        model.addAttribute("codigo", 403);
        return "error";
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public String handleRecursoNoEncontrado(RecursoNoEncontradoException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        model.addAttribute("codigo", 404);
        return "error";
    }

    @ExceptionHandler(CitaDuplicadaException.class)
    public String handleCitaDuplicada(CitaDuplicadaException ex, RedirectAttributes flash) {
        flash.addFlashAttribute("error", ex.getMessage());
        return "redirect:/citas";
    }

    @ExceptionHandler(StockInsuficienteException.class)
    public String handleStockInsuficiente(StockInsuficienteException ex, RedirectAttributes flash) {
        flash.addFlashAttribute("error", ex.getMessage());
        return "redirect:/almacen";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralException(Exception ex, Model model) {
        model.addAttribute("error", "Ocurrió un error inesperado: " + ex.getMessage());
        model.addAttribute("codigo", 500);
        return "error";
    }
}