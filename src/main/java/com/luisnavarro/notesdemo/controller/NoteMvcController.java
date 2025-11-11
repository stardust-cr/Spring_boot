package com.luisnavarro.notesdemo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.luisnavarro.notesdemo.repository.NoteRepository;

@Controller
@RequestMapping("/notes")
public class NoteMvcController {
@Autowired
    private NoteRepository noteRepository;

    // Lista de notas
    @GetMapping("/list-notes")
    public String showAllNotes(Model model) {
        model.addAttribute("notes", noteRepository.findAll());
        return "list_notes";
    }
    @GetMapping("/borrar-nota/{id}")
    public String borrarNota(@PathVariable Long id) {
        if(noteRepository.existsById(id)){
            noteRepository.deleteById(id);
        }
        return "redirect:/notes/list-notes"; // Ahora sí funciona con Thymeleaf
    }
}
