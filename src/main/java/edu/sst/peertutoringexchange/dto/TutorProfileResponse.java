package edu.sst.peertutoringexchange.dto;

import java.util.Set;

public record TutorProfileResponse(Long id, String name, String email, String description, Set<String> tags) {}
