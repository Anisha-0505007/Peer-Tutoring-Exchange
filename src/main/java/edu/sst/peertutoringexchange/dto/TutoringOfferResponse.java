package edu.sst.peertutoringexchange.dto;

import java.util.Set;

public record TutoringOfferResponse(Long id, String title, String description, Set<String> tags, Long ownerId) {}
