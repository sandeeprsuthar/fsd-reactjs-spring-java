package com.sandeeprsuthar.eventhub.dto;

import com.sandeeprsuthar.eventhub.model.Event;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * All request / response DTOs of the API (records).
 * Author: sandeeprsuthar
 */
public final class Dtos {
    private Dtos() {
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    public record RegisterRequest(@NotBlank @Size(min = 3, max = 30) @Pattern(regexp = "[a-z0-9._]+", message = "use lower-case letters, digits, . or _") String username,
                                  @NotBlank @Size(min = 8, message = "password needs at least 8 characters") String password,
                                  @NotBlank String fullName,
                                  @NotBlank @Pattern(regexp = "IT|CE|EC|ME") String branch) {
    }

    public record AuthResponse(String token, String tokenType, long expiresInSeconds, String username, String fullName, String role) {
    }

    public record EventRequest(@NotBlank @Size(max = 80) String title,
                               @Size(max = 400) String description,
                               @NotNull Event.Category category,
                               @NotBlank String venue,
                               @NotNull @Future LocalDateTime startsAt,
                               @Min(1) @Max(1000) int seats) {
    }

    public record EventResponse(Long id, String title, String description, String category, String venue, LocalDateTime startsAt,
                                int seats, long registered, long seatsLeft, boolean registeredByMe) {
    }

    public record RegistrationResponse(Long eventId, String eventTitle, LocalDateTime startsAt, String venue, LocalDateTime registeredAt) {
    }

    public record AttendeeResponse(String username, String fullName, String branch, LocalDateTime registeredAt) {
    }
}
