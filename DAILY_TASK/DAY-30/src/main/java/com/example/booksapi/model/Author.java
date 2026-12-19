package com.example.booksapi.model;
import jakarta.persistence.*;
@Entity @Table(name="authors")
public class Author {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name; private String bio;
 protected Author() {}
 public Author(String name,String bio){this.name=name;this.bio=bio;}
 public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
 public String getBio(){return bio;} public void setBio(String v){bio=v;}
}