package com.example.booksapi.controller;
import com.example.booksapi.dto.AuthorRequest; import com.example.booksapi.model.*; import com.example.booksapi.service.*;
import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/authors")
public class AuthorController {
 private final AuthorService authors; private final BookService books;
 public AuthorController(AuthorService a,BookService b){authors=a;books=b;}
 @GetMapping(produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE}) public List<Author> all(){return authors.findAll();}
 @GetMapping(value="/{id}",produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE}) public Author one(@PathVariable Long id){return authors.findById(id);}
 @PostMapping(consumes={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE},produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE})
 public ResponseEntity<Author> create(@Valid @RequestBody AuthorRequest r){return ResponseEntity.status(201).body(authors.create(r));}
 @PutMapping(value="/{id}",consumes={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE},produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE})
 public Author update(@PathVariable Long id,@Valid @RequestBody AuthorRequest r){return authors.update(id,r);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){authors.delete(id);return ResponseEntity.noContent().build();}
 @GetMapping(value="/{id}/books",produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE})
 public List<Book> booksByAuthor(@PathVariable Long id){return books.findByAuthor(id);}
}