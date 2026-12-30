package com.example.booksapi.controller;

import com.example.booksapi.dto.BorrowRecordResponse;
import com.example.booksapi.security.CustomUserDetails;
import com.example.booksapi.service.BorrowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/borrows")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Borrows", description = "Personal borrow records with ownership checks (IDOR protection)")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @Operation(summary = "List my borrow records", description = "Returns only the authenticated user's borrow history.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Borrow records retrieved"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping(value = "/my", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<BorrowRecordResponse> myBorrows(@AuthenticationPrincipal CustomUserDetails principal) {
        return borrowService.findForUser(principal.getId());
    }

    @Operation(summary = "Get a borrow record by ID (ownership protected)",
            description = "Users may only view their own borrow records; ADMIN users may view any record.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Borrow record retrieved",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BorrowRecordResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden — record belongs to another user",
                    content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Borrow record not found")
    })
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public BorrowRecordResponse one(
            @Parameter(description = "Borrow record ID", example = "1", required = true) @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return borrowService.findByIdWithOwnershipCheck(id, principal);
    }
}
