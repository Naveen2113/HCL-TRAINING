package com.example.booksapi.controller;

import com.example.booksapi.dto.BookResponse;
import com.example.booksapi.dto.CategoryResponse;
import com.example.booksapi.dto.PagedResponse;
import com.example.booksapi.exception.ApiExceptionHandler;
import com.example.booksapi.exception.DuplicateResourceException;
import com.example.booksapi.exception.ResourceNotFoundException;
import com.example.booksapi.service.BookService;
import com.example.booksapi.service.BorrowService;
import com.example.booksapi.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({BookController.class, CategoryController.class})
@Import(ApiExceptionHandler.class)
class BooksApiMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private BorrowService borrowService;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    void listBooks_returnsPagedDto() throws Exception {
        BookResponse book = new BookResponse(1L, "Malgudi Days", "9788185986005", "Fiction",
                1943, 1L, "R. K. Narayan", null, null, 3, 3, Instant.now(), Instant.now(), 0L);
        PagedResponse<BookResponse> page = new PagedResponse<>(List.of(book), 0, 5, 1, 1, true, true, "title: ASC");
        when(bookService.findAll(any())).thenReturn(page);

        mockMvc.perform(get("/api/books?page=0&size=5&sort=title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Malgudi Days"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void createBook_returns400OnInvalidIsbnAndBlankTitle() throws Exception {
        String body = """
                {
                  "title": "",
                  "isbn": "9780451524930",
                  "genre": "Fiction",
                  "publishedYear": 0,
                  "authorId": -1
                }
                """;
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void getBook_returns404ProblemDetail() throws Exception {
        when(bookService.findById(99L)).thenThrow(new ResourceNotFoundException("Book not found: 99"));

        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Book not found: 99"));
    }

    @Test
    void createCategory_returns201() throws Exception {
        CategoryResponse res = new CategoryResponse(1L, "History", "World history", Instant.now(), Instant.now(), 0L);
        when(categoryService.create(any())).thenReturn(res);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"History\",\"description\":\"World history\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("History"));
    }

    @Test
    void createCategory_returns409OnDuplicate() throws Exception {
        when(categoryService.create(any())).thenThrow(new DuplicateResourceException("Category 'History' already exists."));

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"History\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deleteCategory_returns204() throws Exception {
        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isNoContent());
    }
}
