package com.example.booksapi.repository;
import com.example.booksapi.model.Author; import org.springframework.data.jpa.repository.JpaRepository;
public interface AuthorRepository extends JpaRepository<Author,Long> {}