package com.luisnavarro.notesdemo.controller;



import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.luisnavarro.notesdemo.model.Note;
import com.luisnavarro.notesdemo.repository.NoteRepository;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    @Autowired
    private NoteRepository noteRepository;

    @GetMapping
    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }


// ANTES (Para JSON):
// @PostMapping
// public Note createNote(@RequestBody Note note) {
//     return noteRepository.save(note);
// }

// AHORA (Ajuste para Formulario de Thymeleaf):
@PostMapping
// Spring MVC mapeará automáticamente los parámetros del formulario a un objeto Note.
// Importante: ¡Quitar el @RequestBody!
public String createNote(Note note) { 
    noteRepository.save(note);
    // Redirige al usuario a la lista de notas después de guardar
       //return "redirect:/list_notes";
    // return "Nota creada con éxito";
       return "redirect:/list-notes";
}

// Nota: El resto de endpoints REST (@GetMapping("/{id}"), @DeleteMapping, etc.) 
// deben permanecer como estaban, preferiblemente con el manejo de errores mejorado.
// ...
    @GetMapping("/{id}")
    public ResponseEntity<Note> getNoteById(@PathVariable Long id) {
        return noteRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNoteById(@PathVariable Long id) {
        if (!noteRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        noteRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}   