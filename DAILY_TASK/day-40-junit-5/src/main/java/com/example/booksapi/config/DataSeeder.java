package com.example.booksapi.config;

import com.example.booksapi.model.Author;
import com.example.booksapi.model.Book;
import com.example.booksapi.model.Category;
import com.example.booksapi.model.Role;
import com.example.booksapi.model.User;
import com.example.booksapi.repository.AuthorRepository;
import com.example.booksapi.repository.BookRepository;
import com.example.booksapi.repository.CategoryRepository;
import com.example.booksapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Seeds sample authors, books, categories, and optional dev demo users idempotently in dev/local runs.
 * Disabled in the {@code test} profile. Demo user seeding reads passwords from environment variables
 * ({@code DEMO_USER_PASSWORD}, {@code DEMO_ADMIN_PASSWORD}) so no production passwords are hardcoded.
 */
@Configuration
@Profile("!test")
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Value("${app.seed.demo-user-password:}")
    private String demoUserPassword;

    @Value("${app.seed.demo-admin-password:}")
    private String demoAdminPassword;

    @Bean
    CommandLineRunner seed(AuthorRepository authors,
                           BookRepository books,
                           CategoryRepository categories,
                           UserRepository users,
                           PasswordEncoder passwordEncoder) {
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
            if (users.count() == 0) {
                if (demoUserPassword != null && !demoUserPassword.isBlank()) {
                    users.save(new User("reader", "reader@example.com",
                            passwordEncoder.encode(demoUserPassword), Role.USER));
                    log.info("Seeded demo USER account 'reader' using BCrypt password hash.");
                }
                if (demoAdminPassword != null && !demoAdminPassword.isBlank()) {
                    users.save(new User("admin", "admin@example.com",
                            passwordEncoder.encode(demoAdminPassword), Role.ADMIN));
                    log.info("Seeded demo ADMIN account 'admin' using BCrypt password hash.");
                }
            }
        };
    }
}
