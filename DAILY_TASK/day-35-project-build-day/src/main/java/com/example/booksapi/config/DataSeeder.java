package com.example.booksapi.config;

import com.example.booksapi.model.Author;
import com.example.booksapi.model.Book;
import com.example.booksapi.model.Category;
import com.example.booksapi.repository.AuthorRepository;
import com.example.booksapi.repository.BookRepository;
import com.example.booksapi.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Seeds sample authors, books, and categories idempotently in dev/local runs (disabled in tests).
 */
@Configuration
@Profile("!test")
public class DataSeeder {

    @Bean
    CommandLineRunner seed(AuthorRepository authors, BookRepository books, CategoryRepository categories) {
        return args -> {
            if (categories.count() == 0) {
                categories.save(new Category("Fiction", "Imaginative narrative prose works"));
                categories.save(new Category("Classics", "Enduring literary works of recognized value"));
                categories.save(new Category("Dystopian", "Speculative fiction depicting oppressive societies"));
            }
            if (authors.count() == 0 && books.count() == 0) {
                Author narayan = authors.save(new Author("R. K. Narayan", "Indian writer known for Malgudi stories."));
                Author austen = authors.save(new Author("Jane Austen", "English novelist."));
                Author orwell = authors.save(new Author("George Orwell", "English novelist and essayist."));

                books.save(new Book("Malgudi Days", "9788185986005", "Fiction", 1943, narayan, 3));
                books.save(new Book("The Guide", "9780140185539", "Fiction", 1958, narayan, 2));
                books.save(new Book("Pride and Prejudice", "9780141439518", "Romance", 1813, austen, 4));
                books.save(new Book("1984", "9780451524935", "Dystopian", 1949, orwell, 3));
                books.save(new Book("Animal Farm", "9780451526342", "Satire", 1945, orwell, 2));
                books.save(new Book("Emma", "9780141439587", "Romance", 1815, austen, 2));
            }
        };
    }
}
