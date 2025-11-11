package com.luisnavarro.notesdemo.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller; // Asegúrate de importar el repositorio
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.luisnavarro.notesdemo.exceptions.ConcurrencyConflictException;
import com.luisnavarro.notesdemo.model.Note;
import com.luisnavarro.notesdemo.repository.NoteRepository;
import com.luisnavarro.notesdemo.service.NoteService;

import jakarta.validation.Valid;

@Controller
public class PageController { 
    
    @Autowired 
    private NoteRepository noteRepository;

    @Autowired
    private NoteService noteService; // Necesario para listar notas [cite: 86, 87]

    @GetMapping("/menu")
    public String showMenu() {
        return "menu"; // Devuelve menu.html [cite: 147, 150]
    }

    @GetMapping("/new-note")
    public String showNewNoteForm(Model model) {
        // Añade un objeto Note vacío al modelo para que el formulario lo use [cite: 31, 33]
        model.addAttribute("note", new Note());
        return "new_note"; // Devuelve new_note.html [cite: 34]
    }
/* 
    @GetMapping("/list-notes")
    public String showAllNotes(Model model) {
        // Carga todas las notas de la BBDD [cite: 94]
        List<Note> notes = noteService.findAll();
         if (notes == null) {
        notes = new ArrayList<>();
    }
        model.addAttribute("notes", notes); // Añade la lista al modelo [cite: 95]
        return "list_notes"; // Devuelve list_notes.html [cite: 97]
    }
    */
    @GetMapping("/list-notes")
    public String showAllNotes(@RequestParam(required=false) String keyword,Model model){
        List<Note> notes;
        if(keyword!=null&&!keyword.isEmpty()){
            notes=noteRepository.findByTitleContaining(keyword);
        }else{
            notes=noteRepository.findAll();
        }
        model.addAttribute("notes",notes);
        model.addAttribute("keyword",keyword);

        return "list_notes";

    }
    @GetMapping("/delete-note")
    public String showDeleteNotePage() {
        // Simplemente muestra la página con el formulario JS
        return "delete_note"; // Devuelve delete_note.html
    }
    // En PageController.java (@Controller)

/*
public String createNoteFromForm(Note note) {
    noteRepository.save(note);
     //return "list_notes";
     //return "forward:/list-notes";
    return "redirect:/list-notes"; // La lógica MVC: redirigir a otra página.
}*/
@PostMapping("/create-note")
public String createNote(@Valid Note note, BindingResult br, Model model) {
    if (br.hasErrors()) {
        // Si hay errores de validación, volvemos al formulario para mostrarlos
        model.addAttribute("note", note); // Mantenemos los datos introducidos
        // La plantilla new_note.html debe mostrar el error con th:errors
        return "new_note"; 
    }
    noteService.save(note);
    return "redirect:/list-notes"; 
    // Si la validación en el Controller REST fallara, Spring lanza una 
    // MethodArgumentNotValidException que se mapea por defecto a un 400.
}



@GetMapping("/test-500")
public String triggerInternalError() {
    String s = null;
    s.length(); // Esto fuerza un NullPointerException (HTTP 500)
    return "menu"; 
}

@GetMapping("/edit-note/{id}")
public String showEditNoteForm(@PathVariable Long id, Model model) {
    Note note = noteService.findById(id); 
    model.addAttribute("note", note);
    return "edit_note"; // Carga el formulario edit_note.html
}

//@PostMapping("/edit-note/{id}")
@PostMapping("/edit-note/{id}")
public String updateNoteMvc(@PathVariable Long id, @Valid Note note, BindingResult br, Model model) {
    // Reutiliza la lógica de validación 
    if (br.hasErrors()) {
        model.addAttribute("note", note); 
        return "edit_note"; // Vuelve a mostrar la plantilla con errores
    }

    // Lógica para guardar (similar al PUT REST, pero sin DTO)
    Note existingNote = noteService.findById(id);
    
    // ** Lógica de Simulación de Conflicto **: lanzamos la excepción para hacerlo fácil si la nota 
    // contiene en detalle la cadena “CONFLICTO”
    // Si el contenido es "CONFLICTO", lanzamos el error 409
    if ("CONFLICTO".equalsIgnoreCase(existingNote.getContent())) {
        throw new ConcurrencyConflictException("Nota ID " + id);
    }
    // ** Fin de la Simulación **

    
        existingNote.setTitle(note.getTitle());
    existingNote.setContent(note.getContent());
    noteService.save(existingNote);
    return "redirect:/list-notes"; // PRG - Redirección 302
    //return "redirect:/list-notes"; 

   
}


}