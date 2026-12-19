package com.example.booksapi.model;
import jakarta.persistence.*;
@Entity @Table(name="books")
public class Book {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String title;
 @Column(nullable=false,unique=true) private String isbn;
 private String genre; private Integer publishedYear;
 @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="author_id") private Author author;
 protected Book() {}
 public Book(String title,String isbn,String genre,Integer year,Author author){this.title=title;this.isbn=isbn;this.genre=genre;this.publishedYear=year;this.author=author;}
 public Long getId(){return id;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getIsbn(){return isbn;} public void setIsbn(String v){isbn=v;}
 public String getGenre(){return genre;} public void setGenre(String v){genre=v;}
 public Integer getPublishedYear(){return publishedYear;} public void setPublishedYear(Integer v){publishedYear=v;}
 public Author getAuthor(){return author;} public void setAuthor(Author v){author=v;}
}