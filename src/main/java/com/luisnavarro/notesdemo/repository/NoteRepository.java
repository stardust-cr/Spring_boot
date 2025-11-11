package com.luisnavarro.notesdemo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.luisnavarro.notesdemo.model.Note;

public interface NoteRepository extends JpaRepository<Note, Long> {
    //añado el metodo
    List<Note> findByTitleContaining(String keyword);
    //comprobar el titulo
    boolean existsByTitle(String title);
    
}