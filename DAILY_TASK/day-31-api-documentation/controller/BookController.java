package com.example.booksapi.controller;

import com.example.booksapi.dto.BookPatchRequest;
import com.example.booksapi.dto.BookRequest;
import com.example.booksapi.model.Book;
import com.example.booksapi.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books", description = "Operations for managing books in the catalog")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @Operation(summary = "List all books", description = "Returns all books currently stored in the catalog.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = Book.class)),
                            examples = @ExampleObject(name = "BooksList",
                                    value = "[{\"id\":1,\"title\":\"Malgudi Days\",\"isbn\":\"9788185986005\",\"genre\":\"Fiction\",\"publishedYear\":1943,\"author\":{\"id\":1,\"name\":\"R. K. Narayan\",\"bio\":\"Indian writer known for Malgudi stories.\"}}]"))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<Book> all() {
        return service.findAll();
    }

    @Operation(summary = "Get book by ID", description = "Retrieves a single book by its unique identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Book.class),
                            examples = @ExampleObject(name = "BookFound",
                                    value = "{\"id\":1,\"title\":\"Malgudi Days\",\"isbn\":\"9788185986005\",\"genre\":\"Fiction\",\"publishedYear\":1943,\"author\":{\"id\":1,\"name\":\"R. K. Narayan\",\"bio\":\"Indian writer known for Malgudi stories.\"}}"))),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "BookNotFound",
                                    value = "{\"type\":\"https://api.example.com/problems/404\",\"title\":\"Resource not found\",\"status\":404,\"detail\":\"Book not found: 99\"}"))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public Book one(@Parameter(description = "Unique identifier of the book", example = "1", required = true)
                    @PathVariable Long id) {
        return service.findById(id);
    }

    @Operation(summary = "Create a new book", description = "Validates and persists a new book linked to an existing author.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Book.class),
                            examples = @ExampleObject(name = "CreatedBook",
                                    value = "{\"id\":4,\"title\":\"1984\",\"isbn\":\"9780451524935\",\"genre\":\"Dystopian\",\"publishedYear\":1949,\"author\":{\"id\":1,\"name\":\"R. K. Narayan\",\"bio\":\"Indian writer known for Malgudi stories.\"}}"))),
            @ApiResponse(responseCode = "400", description = "Validation failed or malformed JSON/XML",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "ValidationError",
                                    value = "{\"type\":\"https://api.example.com/problems/400\",\"title\":\"Validation failed\",\"status\":400,\"detail\":\"One or more request fields are invalid.\",\"errors\":[{\"field\":\"isbn\",\"message\":\"ISBN must be a valid ISBN-10 or ISBN-13\"}]}"))),
            @ApiResponse(responseCode = "404", description = "Referenced author not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Duplicate ISBN or database constraint conflict",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "DuplicateIsbn",
                                    value = "{\"type\":\"https://api.example.com/problems/409\",\"title\":\"Conflict\",\"status\":409,\"detail\":\"A record with the supplied unique value already exists or violates a database constraint.\"}"))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Book> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Book details to create", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookRequest.class),
                            examples = @ExampleObject(name = "CreateBookExample",
                                    value = "{\"title\":\"1984\",\"isbn\":\"9780451524935\",\"genre\":\"Dystopian\",\"publishedYear\":1949,\"authorId\":1}")))
            @Valid @RequestBody BookRequest r) {
        return ResponseEntity.status(201).body(service.create(r));
    }

    @Operation(summary = "Replace an existing book", description = "Fully replaces an existing book's attributes by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book replaced successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Book.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed or malformed request",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Book or author not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Duplicate ISBN conflict",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping(value = "/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public Book replace(@Parameter(description = "Unique identifier of the book", example = "1", required = true)
                        @PathVariable Long id,
                        @Valid @RequestBody BookRequest r) {
        return service.replace(id, r);
    }

    @Operation(summary = "Partially update a book", description = "Updates one or more supplied fields on an existing book.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book updated successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Book.class))),
            @ApiResponse(responseCode = "400", description = "No fields supplied or invalid field values",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Book or author not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Duplicate ISBN conflict",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping(value = "/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, "application/merge-patch+json"},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public Book patch(@Parameter(description = "Unique identifier of the book", example = "1", required = true)
                      @PathVariable Long id,
                      @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Subset of book fields to update", required = true,
                              content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                      schema = @Schema(implementation = BookPatchRequest.class),
                                      examples = @ExampleObject(name = "PatchGenreExample",
                                              value = "{\"genre\":\"Classic Fiction\"}")))
                      @Valid @RequestBody BookPatchRequest changes) {
        if (!changes.hasAnyField()) {
            throw new IllegalArgumentException("PATCH body must contain at least one supported field");
        }
        Map<String, Object> fields = new HashMap<>();
        if (changes.title() != null) fields.put("title", changes.title());
        if (changes.isbn() != null) fields.put("isbn", changes.isbn());
        if (changes.genre() != null) fields.put("genre", changes.genre());
        if (changes.publishedYear() != null) fields.put("publishedYear", changes.publishedYear());
        if (changes.authorId() != null) fields.put("authorId", changes.authorId());
        return service.patch(id, fields);
    }

    @Operation(summary = "Delete a book", description = "Deletes an existing book from the catalog by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Unique identifier of the book", example = "1", required = true)
                                       @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
