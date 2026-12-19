package com.example.booksapi.config;
import com.example.booksapi.model.*; import com.example.booksapi.repository.*; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.*;
@Configuration public class DataSeeder {
 @Bean CommandLineRunner seed(AuthorRepository authors,BookRepository books){return args->{if(authors.count()==0){
 Author narayan=authors.save(new Author("R. K. Narayan","Indian writer known for Malgudi stories."));
 Author austen=authors.save(new Author("Jane Austen","English novelist."));
 books.save(new Book("Malgudi Days","9788185986005","Fiction",1943,narayan));
 books.save(new Book("The Guide","9780140185539","Fiction",1958,narayan));
 books.save(new Book("Pride and Prejudice","9780141439518","Romance",1813,austen));
 }};}
}