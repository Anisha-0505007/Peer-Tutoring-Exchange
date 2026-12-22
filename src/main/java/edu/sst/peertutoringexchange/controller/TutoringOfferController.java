package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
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
 * REST controller exposing CRUD, tag-search, and owner-lookup endpoints for tutoring offers.
 */
@RestController
@RequestMapping("/api/listings")
public class TutoringOfferController {

    private final TutoringOfferService service;

    public TutoringOfferController(TutoringOfferService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutoringOfferResponse create(@Valid @RequestBody TutoringOfferCreateRequest r) {
        return service.create(r);
    }

    @GetMapping
    public List<TutoringOfferResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TutoringOfferResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TutoringOfferResponse replace(
            @PathVariable Long id,
            @Valid @RequestBody TutoringOfferReplaceRequest r
    ) {
        return service.replace(id, r);
    }

    @PatchMapping("/{id}")
    public TutoringOfferResponse patch(
            @PathVariable Long id,
            @RequestBody TutoringOfferPatchRequest r
    ) {
        return service.patch(id, r);
    }

    @GetMapping("/search")
    public List<TutoringOfferResponse> searchByTag(@RequestParam String tag) {
        return service.searchByTag(tag);
    }

    @GetMapping("/by-owner/{ownerId}")
    public List<TutoringOfferResponse> findByOwnerId(@PathVariable Long ownerId) {
        return service.findByOwnerId(ownerId);
    }
}
