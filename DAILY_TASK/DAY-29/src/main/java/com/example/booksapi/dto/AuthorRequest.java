package com.example.booksapi.dto;
import jakarta.validation.constraints.NotBlank;
public record AuthorRequest(@NotBlank String name,String bio) {}