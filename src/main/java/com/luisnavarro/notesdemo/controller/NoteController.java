package com.luisnavarro.notesdemo.controller;




import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.luisnavarro.notesdemo.dto.NoteStatsDTO;
import com.luisnavarro.notesdemo.exceptions.ConflictException;
import com.luisnavarro.notesdemo.model.Note;
import com.luisnavarro.notesdemo.repository.NoteRepository;
import com.luisnavarro.notesdemo.service.NoteService;



@RestController
@RequestMapping("/api/notes")
public class NoteController {

    @Autowired
    private NoteService noteService;

    @Autowired
    private NoteRepository noteRepository;

    @GetMapping
    public List<Note> getAllNotes() {
        return noteService.findAll();
    }


    @PostMapping("/create-note")
public ResponseEntity<String> createNote(@RequestParam String title, @RequestParam String content){
    if (content != null && content.contains("DUPLICADO")) {
            throw new ConflictException("No se puede poner esa palabra");
        }
    if (content != null && content.length() < 10) {
        throw new ConflictException("No se puede poner esa palabra");
    }
    Note note= new Note();
    note.setTitle(title);
    note.setContent(content);
    noteRepository.save(note);
    return ResponseEntity.status(201).body("Se creo la nota");
    
}

// En RestController (Para JSON):
 @PostMapping
 public Note createNote(@RequestBody Note note) {
    
     return noteService.save(note);
 }


 @GetMapping("/stats")
public NoteStatsDTO getNotesStatistics() {
    // El Service nos devuelve el objeto estructurado
    return noteService.getNotesStatistics(); 
    
}

 // En MVC Controller (Ajuste para Formulario de Thymeleaf):
/*
 @PostMapping
 Spring MVC mapeará automáticamente los parámetros del formulario a un objeto Note.
 Importante: ¡Quitar el @RequestBody!
public String createNote(Note note) { 
    noteRepository.save(note);
     Redirige al usuario a la lista de notas después de guardar
       //return "redirect:/list_notes";
     return "Nota creada con éxito";
       return "redirect:/list-notes";
}
       */

// Nota: El resto de endpoints REST (@GetMapping("/{id}"), @DeleteMapping, etc.) 
// deben permanecer como estaban, preferiblemente con el manejo de errores mejorado.
// ...
    /*
    @GetMapping("/{id}")
    public ResponseEntity<Note> getNoteById(@PathVariable Long id) {
        return noteRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
     */
    // Dentro de NoteController.java (@RestController)
@GetMapping("/{id}")
public Note getNoteById(@PathVariable Long id) {
    // Usamos orElseThrow para lanzar nuestra excepción personalizada
    return noteService.findById(id);
       
    // Ahora, si no existe, Spring intercepta la excepción y devuelve 404 NOT FOUND
}

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNoteById(@PathVariable Long id) {
        
        noteService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    // En NoteController.java (@RestController)
// @PutMapping("/{id}")
//public Note updateNote(@PathVariable Long id, @Valid @RequestBody Note noteDetails) {
    // 1. Reutiliza la gestión del 404 de NoteNotFoundException
  //  return noteService.update(id, noteDetails);
    // ** Fin de la Simulación **

//}



//mostrando las notas
@GetMapping("/list-notes")
public String showAllNotes(@RequestParam(required=false) String keyword, Model model) {
    List<Note> notes;
    if(keyword!=null&&!keyword.isEmpty()){
        notes= noteRepository.findByTitleContaining("keyword");

    }else{
        notes=noteRepository.findAll();
    }
    model.addAttribute("notes",notes);
    model.addAttribute("keyword",keyword);
    return "list_notes";
}

@GetMapping("/test-500")
public void testServerError() {
    // Simulamos un NullPointerException
    String value = null;
    value.length(); // Esto lanzará NullPointerException
}

@GetMapping("/borrar-nota/{id}")
    public String mostrarFormularioBorrado(@PathVariable Long id, Model model) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nota no encontrada: " + id));
        model.addAttribute("note", note);
        return "borrar_note"; // template de confirmación
    }

    // Borrado confirmado
    @PostMapping("/borrar-nota-confirmado/{id}")
    public String borrarNotaConfirmado(@PathVariable Long id) {
        noteRepository.deleteById(id);
        return "redirect:/notes/list-notes";
    }

    @GetMapping("/edit-note/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Note note = noteService.findById(id);
        model.addAttribute("note", note);
        return "edit_note"; 
    }

    @PostMapping("/edit-note/{id}")
    public String updateNote(@PathVariable Long id, @ModelAttribute Note note) {
        noteService.update(id, note);
        return "redirect:/list-notes";
    }

}   