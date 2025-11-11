package com.luisnavarro.notesdemo.service;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.luisnavarro.notesdemo.dto.NoteStatsDTO;
import com.luisnavarro.notesdemo.exceptions.ConcurrencyConflictException;
import com.luisnavarro.notesdemo.exceptions.ConflictException;
import com.luisnavarro.notesdemo.exceptions.NoteNotFoundException;
import com.luisnavarro.notesdemo.model.Note;
import com.luisnavarro.notesdemo.repository.NoteRepository;
@Service // Marca esta clase como un Bean de Servicio
public class NoteService {
    private final NoteRepository noteRepository;
//Aquí se inyecta el $NoteRepository$ y se implementa la lógica actual que está en tus $Controllers$.
    // Inyección por constructor (preferida sobre @Autowired en campo)
    @Autowired
    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public NoteStatsDTO getNotesStatistics(){
        List<Note>notes= noteRepository.findAll();
        long totalNotes=notes.size();
        double averageLength=notes.stream()
        .mapToInt(note->note.getContent().length())
        .average()
        .orElse(0.0);

        String longestTitle=notes.stream()
            .max((a,b)->Integer.compare(a.getTitle().length(),b.getTitle().length()))
            .map(Note::getTitle)
            .orElse(null);
            
        
        return new NoteStatsDTO(totalNotes,averageLength,longestTitle);
    }

public List<Note> getNotes() {
    return noteRepository.findAll();
}

    public List<Note> findAll() {
        List<Note> notes = noteRepository.findAll();
        notes.sort(Comparator.comparing(Note::getCreatedAt).reversed());
        return notes;
    }
    public Note findById(Long id) {
        // Mueve la lógica de error 404 del Controller REST/MVC al Service
        return noteRepository.findById(id)
            .orElseThrow(() -> new NoteNotFoundException(id));
    }
    public Note save(Note note) {
        if (note.getContent() != null && note.getContent().contains("DUPLICADO")) {
            throw new ConflictException("No se puede poner esa palabra");
        }

        // Validación título
        if (note.getTitle() != null && noteRepository.existsByTitle(note.getTitle())) {
            throw new ConflictException("Ya existe una nota con ese título");
        }

        return noteRepository.save(note);


    }
    public void deleteById(Long id) {
        if (!noteRepository.existsById(id)) {
            // Lógica de validación de existencia antes de borrar (opcional, pero útil)
            throw new NoteNotFoundException(id); 
        }
        noteRepository.deleteById(id);
    }
    public Note update(Long id, Note noteDetails) {
        // 1. Reutiliza la gestión del 404
        Note existingNote = findById(id); // Usa findById() para rehusar la lógica de excepción

        // 2. ** Lógica de Simulación de Conflicto ** (Movida del Controller)
        if ("CONFLICTO".equalsIgnoreCase(noteDetails.getContent())) {
            throw new ConcurrencyConflictException("Nota ID " + id);
        }
        // ** Fin de la Simulación **

        // 3. Aplica las actualizaciones
        existingNote.setTitle(noteDetails.getTitle());
        existingNote.setContent(noteDetails.getContent());
        
        // 4. Guarda y devuelve
        return noteRepository.save(existingNote);
    }
    // Puedes añadir métodos de negocio más complejos aquí si fueran necesarios
    //para que el el servicio lo tenga

}
