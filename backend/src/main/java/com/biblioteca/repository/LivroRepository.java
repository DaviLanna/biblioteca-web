package com.biblioteca.repository;

import com.biblioteca.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LivroRepository extends JpaRepository<Livro, Long> {

    /** Lista todos os livros em ordem alfabética de título. */
    List<Livro> findAllByOrderByTituloAsc();

    /** Lista os livros de um autor (usa a FK autor_id), ordenados por título. */
    List<Livro> findByAutorIdOrderByTituloAsc(Long autorId);
}
