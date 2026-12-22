package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/**
 * REST controller exposing CRUD and tag-search endpoints for tutor profiles.
 */
@RestController
@RequestMapping("/api/profiles")
public class TutorProfileController {

    private final TutorProfileService service;

    public TutorProfileController(TutorProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutorProfileResponse create(@Valid @RequestBody TutorProfileCreateRequest r) {
        return service.create(r);
    }

    @GetMapping
    public List<TutorProfileResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TutorProfileResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TutorProfileResponse replace(
            @PathVariable Long id,
            @Valid @RequestBody TutorProfileReplaceRequest r
    ) {
        return service.replace(id, r);
    }

    @PatchMapping("/{id}")
    public TutorProfileResponse patch(
            @PathVariable Long id,
            @RequestBody TutorProfilePatchRequest r
    ) {
        return service.patch(id, r);
    }

    @GetMapping("/search")
    public List<TutorProfileResponse> searchByTag(@RequestParam String tag) {
        return service.searchByTag(tag);
    }
}
