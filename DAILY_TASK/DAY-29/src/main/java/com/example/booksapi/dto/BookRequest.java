package com.example.booksapi.dto;
import jakarta.validation.constraints.*;
public record BookRequest(@NotBlank String title,@NotBlank String isbn,String genre,Integer publishedYear,@NotNull Long authorId) {}