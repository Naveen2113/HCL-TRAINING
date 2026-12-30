package com.example.booksapi.integration;

import com.example.booksapi.dto.BorrowBookRequest;
import com.example.booksapi.exception.BookBorrowException;
import com.example.booksapi.model.Author;
import com.example.booksapi.model.Book;
import com.example.booksapi.repository.AuthorRepository;
import com.example.booksapi.repository.BookRepository;
import com.example.booksapi.repository.BorrowRecordRepository;
import com.example.booksapi.repository.CategoryRepository;
import com.example.booksapi.service.BorrowService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BooksApiIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private AuthorRepository authorRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private BorrowRecordRepository borrowRecordRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private BorrowService borrowService;

    private Author narayan;
    private Author orwell;
    private Book malgudi;
    private Book nineteenEightyFour;

    @BeforeEach
    void setUp() {
        borrowRecordRepository.deleteAll();
        bookRepository.deleteAll();
        categoryRepository.deleteAll();
        authorRepository.deleteAll();

        narayan = authorRepository.save(new Author("R. K. Narayan", "Indian writer"));
        orwell = authorRepository.save(new Author("George Orwell", "English novelist"));

        malgudi = bookRepository.save(new Book("Malgudi Days", "9788185986005", "Fiction", 1943, narayan, 2));
        nineteenEightyFour = bookRepository.save(new Book("1984", "9780451524935", "Dystopian", 1949, orwell, 1));
    }

    @Test
    void derivedJpqlAndNativeQueriesWork() {
        assertThat(bookRepository.findByTitle("Malgudi Days")).hasSize(1);
        assertThat(bookRepository.findByAuthor_NameContainingIgnoreCase("narayan")).hasSize(1);
        assertThat(bookRepository.findByAuthorContainingIgnoreCase("orwell")).hasSize(1);
        assertThat(bookRepository.findByIsbn("9780451524935")).isPresent();

        List<Book> jpql = bookRepository.findByGenreSinceYear("Dystopian", 1940);
        assertThat(jpql).extracting(Book::getTitle).containsExactly("1984");

        List<Book> nativeRes = bookRepository.findRecentBooksNative(1945);
        assertThat(nativeRes).extracting(Book::getTitle).containsExactly("1984");
    }

    @Test
    @WithMockUser(roles = "USER")
    void paginationAndSortingWorkWithoutNPlusOneErrors() throws Exception {
        mockMvc.perform(get("/api/books?page=0&size=1&sort=title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("1984"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));

        mockMvc.perform(get("/api/books?page=0&size=2&sort=author,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].authorName").value("R. K. Narayan"))
                .andExpect(jsonPath("$.content[1].authorName").value("George Orwell"));
    }

    @Test
    void borrowTransactionCommitsAndRollsBackOnCheckedException() throws Exception {
        borrowService.borrowBook(malgudi.getId(), new BorrowBookRequest("Asha"));
        Book afterFirst = bookRepository.findById(malgudi.getId()).orElseThrow();
        assertThat(afterFirst.getAvailableCopies()).isEqualTo(1);
        assertThat(borrowRecordRepository.findByBookIdOrderByBorrowedAtDesc(malgudi.getId())).hasSize(1);

        assertThatThrownBy(() -> borrowService.borrowBook(malgudi.getId(), new BorrowBookRequest("Asha")))
                .isInstanceOf(BookBorrowException.class)
                .hasMessageContaining("already has an active loan");

        Book afterRollback = bookRepository.findById(malgudi.getId()).orElseThrow();
        assertThat(afterRollback.getAvailableCopies()).isEqualTo(1);
        assertThat(borrowRecordRepository.findByBookIdOrderByBorrowedAtDesc(malgudi.getId())).hasSize(1);

        borrowService.returnBook(malgudi.getId(), new BorrowBookRequest("Asha"));
        assertThat(bookRepository.findById(malgudi.getId()).orElseThrow().getAvailableCopies()).isEqualTo(2);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void optimisticLockingPreventsLostUpdatesBothInJpaAndRestApi() throws Exception {
        Book copyA = bookRepository.findById(nineteenEightyFour.getId()).orElseThrow();
        Book copyB = bookRepository.findById(nineteenEightyFour.getId()).orElseThrow();

        copyA.setGenre("Political Fiction");
        bookRepository.saveAndFlush(copyA);

        copyB.setGenre("Classic Dystopian");
        assertThatThrownBy(() -> bookRepository.saveAndFlush(copyB))
                .isInstanceOf(OptimisticLockingFailureException.class);

        String staleUpdate = """
                {
                  "title": "1984",
                  "isbn": "9780451524935",
                  "genre": "Stale Genre",
                  "publishedYear": 1949,
                  "authorId": %d,
                  "totalCopies": 1,
                  "version": 0
                }
                """.formatted(orwell.getId());

        mockMvc.perform(put("/api/books/" + nineteenEightyFour.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(staleUpdate))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Concurrent modification conflict"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void categoryCrudLifecycleWorksEndToEnd() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Classics\",\"description\":\"Timeless literature\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Classics"))
                .andReturn();

        JsonNode node = objectMapper.readTree(created.getResponse().getContentAsString());
        long id = node.get("id").asLong();
        long version = node.get("version").asLong();

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"classics\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/categories?page=0&size=10&sort=name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Classics"));

        mockMvc.perform(put("/api/categories/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Classics\",\"description\":\"Updated\",\"version\":" + version + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Updated"));

        mockMvc.perform(put("/api/categories/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Classics\",\"description\":\"Stale\",\"version\":" + version + "}"))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/categories/" + id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/categories/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void openApiDocsAndSwaggerUiAreAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/books']").exists())
                .andExpect(jsonPath("$.paths['/api/authors']").exists())
                .andExpect(jsonPath("$.paths['/api/categories']").exists())
                .andExpect(jsonPath("$.paths['/api/books/{id}/borrows']").exists())
                .andExpect(jsonPath("$.paths['/auth/login']").exists())
                .andExpect(jsonPath("$.paths['/auth/refresh']").exists())
                .andExpect(jsonPath("$.paths['/auth/logout']").exists())
                .andExpect(jsonPath("$.paths['/api/borrows/{id}']").exists())
                .andExpect(jsonPath("$.paths['/api/admin/users']").exists())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth").exists());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }
}
