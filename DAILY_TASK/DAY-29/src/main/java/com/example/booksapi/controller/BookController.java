package com.example.booksapi.controller;
import com.example.booksapi.dto.BookRequest; import com.example.booksapi.model.Book; import com.example.booksapi.service.BookService;
import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/books")
public class BookController {
 private final BookService service; public BookController(BookService s){service=s;}
 @GetMapping(produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE}) public List<Book> all(){return service.findAll();}
 @GetMapping(value="/{id}",produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE}) public Book one(@PathVariable Long id){return service.findById(id);}
 @PostMapping(consumes={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE},produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE})
 public ResponseEntity<Book> create(@Valid @RequestBody BookRequest r){return ResponseEntity.status(201).body(service.create(r));}
 @PutMapping(value="/{id}",consumes={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE},produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE})
 public Book replace(@PathVariable Long id,@Valid @RequestBody BookRequest r){return service.replace(id,r);}
 @PatchMapping(value="/{id}",consumes={MediaType.APPLICATION_JSON_VALUE,"application/merge-patch+json"},produces={MediaType.APPLICATION_JSON_VALUE,MediaType.APPLICATION_XML_VALUE})
 public Book patch(@PathVariable Long id,@RequestBody Map<String,Object> changes){return service.patch(id,changes);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}