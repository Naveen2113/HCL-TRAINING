package com.example.booksapi.service;

import com.example.booksapi.dto.AuthorRequest;
import com.example.booksapi.dto.AuthorResponse;
import com.example.booksapi.exception.ResourceNotFoundException;
import com.example.booksapi.model.Author;
import com.example.booksapi.repository.AuthorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository authors;

    public AuthorService(AuthorRepository authors) {
        this.authors = authors;
    }

    public List<AuthorResponse> findAll() {
        return authors.findAll().stream().map(this::toResponse).toList();
    }

    public AuthorResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public Author getEntity(Long id) {
        return authors.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + id));
    }

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        Author author = new Author(request.name().trim(), request.bio());
        return toResponse(authors.save(author));
    }

    @Transactional
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = getEntity(id);
        author.setName(request.name().trim());
        author.setBio(request.bio());
        return toResponse(authors.save(author));
    }

    @Transactional
    public void delete(Long id) {
        if (!authors.existsById(id)) {
            throw new ResourceNotFoundException("Author not found: " + id);
        }
        authors.deleteById(id);
    }

    private AuthorResponse toResponse(Author author) {
        return new AuthorResponse(
                author.getId(),
                author.getName(),
                author.getBio(),
                author.getCreatedAt(),
                author.getVersion()
        );
    }
}
