package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record TutoringOfferReplaceRequest(@NotBlank @Size(max = 255) String title, @NotBlank @Size(max = 2000) String description, @NotEmpty Set<@NotBlank @Size(max = 255) String> tags, @NotNull @Positive Long ownerId) {}
