package com.example.booksapi.controller;

import com.example.booksapi.dto.AuthorRequest;
import com.example.booksapi.model.Author;
import com.example.booksapi.model.Book;
import com.example.booksapi.service.AuthorService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
@Tag(name = "Authors", description = "Operations for managing authors and retrieving their books")
public class AuthorController {

    private final AuthorService authors;
    private final BookService books;

    public AuthorController(AuthorService authors, BookService books) {
        this.authors = authors;
        this.books = books;
    }

    @Operation(summary = "List all authors", description = "Retrieves every author stored in the system.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authors retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = Author.class)),
                            examples = @ExampleObject(name = "AuthorsList",
                                    value = "[{\"id\":1,\"name\":\"R. K. Narayan\",\"bio\":\"Indian writer known for Malgudi stories.\"}]"))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<Author> all() {
        return authors.findAll();
    }

    @Operation(summary = "Get author by ID", description = "Retrieves a single author by its unique identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Author found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Author.class),
                            examples = @ExampleObject(name = "AuthorFound",
                                    value = "{\"id\":1,\"name\":\"R. K. Narayan\",\"bio\":\"Indian writer known for Malgudi stories.\"}"))),
            @ApiResponse(responseCode = "404", description = "Author not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(name = "NotFound",
                                    value = "{\"type\":\"https://api.example.com/problems/404\",\"title\":\"Resource not found\",\"status\":404,\"detail\":\"Author not found: 99\"}"))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public Author one(@Parameter(description = "Unique identifier of the author", example = "1", required = true)
                      @PathVariable Long id) {
        return authors.findById(id);
    }

    @Operation(summary = "Create a new author", description = "Creates a new author record after validating the request payload.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Author created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Author.class),
                            examples = @ExampleObject(name = "CreatedAuthor",
                                    value = "{\"id\":3,\"name\":\"George Orwell\",\"bio\":\"English novelist and essayist.\"}"))),
            @ApiResponse(responseCode = "400", description = "Validation failed or malformed request",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Conflict with existing author constraint",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Author> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Author details to create", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AuthorRequest.class),
                            examples = @ExampleObject(name = "CreateAuthorExample",
                                    value = "{\"name\":\"George Orwell\",\"bio\":\"English novelist and essayist.\"}")))
            @Valid @RequestBody AuthorRequest r) {
        return ResponseEntity.status(201).body(authors.create(r));
    }

    @Operation(summary = "Update an author", description = "Replaces an existing author's details by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Author updated successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Author.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed or malformed request",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Author not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Database constraint conflict",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping(value = "/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public Author update(@Parameter(description = "Unique identifier of the author", example = "1", required = true)
                         @PathVariable Long id,
                         @Valid @RequestBody AuthorRequest r) {
        return authors.update(id, r);
    }

    @Operation(summary = "Delete an author", description = "Deletes an existing author by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Author deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Author not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Cannot delete author with existing books",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Unique identifier of the author", example = "1", required = true)
                                       @PathVariable Long id) {
        authors.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List books by author", description = "Returns all books written by the specified author.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = Book.class)))),
            @ApiResponse(responseCode = "404", description = "Author not found",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/{id}/books", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<Book> booksByAuthor(@Parameter(description = "Unique identifier of the author", example = "1", required = true)
                                    @PathVariable Long id) {
        return books.findByAuthor(id);
    }
}
