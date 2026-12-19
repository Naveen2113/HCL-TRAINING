package com.example.booksapi.service;
import com.example.booksapi.dto.AuthorRequest; import com.example.booksapi.model.Author; import com.example.booksapi.repository.AuthorRepository;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.util.*;
@Service @Transactional
public class AuthorService {
 private final AuthorRepository repo; public AuthorService(AuthorRepository r){repo=r;}
 public List<Author> findAll(){return repo.findAll();}
 public Author findById(Long id){return repo.findById(id).orElseThrow(()->new NoSuchElementException("Author not found: "+id));}
 public Author create(AuthorRequest r){return repo.save(new Author(r.name(),r.bio()));}
 public Author update(Long id,AuthorRequest r){Author a=findById(id);a.setName(r.name());a.setBio(r.bio());return repo.save(a);}
 public void delete(Long id){if(!repo.existsById(id))throw new NoSuchElementException("Author not found: "+id);repo.deleteById(id);}
}