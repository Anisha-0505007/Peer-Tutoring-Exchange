package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record TutorProfileReplaceRequest(@NotBlank @Size(max = 255) String name, @NotBlank @Email String email, @NotBlank @Size(max = 2000) String description, @NotEmpty Set<@NotBlank @Size(max = 255) String> tags) {}
