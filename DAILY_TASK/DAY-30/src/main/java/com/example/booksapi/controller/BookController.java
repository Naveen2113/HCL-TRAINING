package com.example.booksapi.controller;
import com.example.booksapi.dto.BookRequest; import com.example.booksapi.dto.BookPatchRequest; import com.example.booksapi.model.Book; import com.example.booksapi.service.BookService;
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
 public Book patch(@PathVariable Long id,@Valid @RequestBody BookPatchRequest changes){
  if (!changes.hasAnyField()) throw new IllegalArgumentException("PATCH body must contain at least one supported field");
  Map<String,Object> fields = new HashMap<>();
  if(changes.title()!=null) fields.put("title",changes.title());
  if(changes.isbn()!=null) fields.put("isbn",changes.isbn());
  if(changes.genre()!=null) fields.put("genre",changes.genre());
  if(changes.publishedYear()!=null) fields.put("publishedYear",changes.publishedYear());
  if(changes.authorId()!=null) fields.put("authorId",changes.authorId());
  return service.patch(id,fields);
 }
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}