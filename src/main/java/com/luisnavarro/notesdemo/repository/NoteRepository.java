package com.luisnavarro.notesdemo.repository;


import com.luisnavarro.notesdemo.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<Note, Long> {
}