package com.example.booksapi.service;
import com.example.booksapi.dto.BookRequest; import com.example.booksapi.model.*; import com.example.booksapi.repository.*;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.util.*;
@Service @Transactional
public class BookService {
 private final BookRepository books; private final AuthorRepository authors;
 public BookService(BookRepository b,AuthorRepository a){books=b;authors=a;}
 public List<Book> findAll(){return books.findAll();}
 public Book findById(Long id){return books.findById(id).orElseThrow(()->new NoSuchElementException("Book not found: "+id));}
 public Book create(BookRequest r){Author a=author(r.authorId());return books.save(new Book(r.title(),r.isbn(),r.genre(),r.publishedYear(),a));}
 public Book replace(Long id,BookRequest r){Book b=findById(id);b.setTitle(r.title());b.setIsbn(r.isbn());b.setGenre(r.genre());b.setPublishedYear(r.publishedYear());b.setAuthor(author(r.authorId()));return books.save(b);}
 public Book patch(Long id,Map<String,Object> changes){
  Book b=findById(id);
  for(var e:changes.entrySet()){Object v=e.getValue(); switch(e.getKey()){
   case "title" -> b.setTitle(requiredText(v,"title"));
   case "isbn" -> b.setIsbn(requiredText(v,"isbn"));
   case "genre" -> b.setGenre(v==null?null:String.valueOf(v));
   case "publishedYear" -> b.setPublishedYear(v==null?null:integer(v));
   case "authorId" -> {if(v==null)throw new IllegalArgumentException("authorId cannot be null");b.setAuthor(author(number(v)));}
   default -> throw new IllegalArgumentException("Unsupported PATCH field: "+e.getKey());
  }} return books.save(b);
 }
 public void delete(Long id){if(!books.existsById(id))throw new NoSuchElementException("Book not found: "+id);books.deleteById(id);}
 public List<Book> findByAuthor(Long id){if(!authors.existsById(id))throw new NoSuchElementException("Author not found: "+id);return books.findByAuthorId(id);}
 private Author author(Long id){return authors.findById(id).orElseThrow(()->new NoSuchElementException("Author not found: "+id));}
 private String requiredText(Object v,String k){if(v==null||String.valueOf(v).isBlank())throw new IllegalArgumentException(k+" cannot be blank");return String.valueOf(v);}
 private Integer integer(Object v){try{return Integer.valueOf(String.valueOf(v));}catch(Exception e){throw new IllegalArgumentException("publishedYear must be an integer");}}
 private Long number(Object v){try{return Long.valueOf(String.valueOf(v));}catch(Exception e){throw new IllegalArgumentException("authorId must be a number");}}
}