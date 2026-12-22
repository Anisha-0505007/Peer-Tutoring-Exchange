package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Set;

/**
 * Business logic for creating, retrieving, updating, and searching tutoring offers.
 */
@Service
@Transactional
public class TutoringOfferService {

    private final TutoringOfferRepository repo;
    private final Validator validator;
    private final TutorProfileRepository profiles;

    public TutoringOfferService(
            TutoringOfferRepository repo,
            Validator validator,
            TutorProfileRepository profiles
    ) {
        this.repo = repo;
        this.validator = validator;
        this.profiles = profiles;
    }

    private static ResponseStatusException missing(String resource) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, resource + " not found");
    }

    private TutoringOffer entity(Long id) {
        return repo.findById(id).orElseThrow(() -> missing("Record"));
    }

    private TutoringOfferResponse response(TutoringOffer e) {
        return new TutoringOfferResponse(
                e.getId(),
                e.getTitle(),
                e.getDescription(),
                Set.copyOf(e.getTags()),
                e.getOwner().getId()
        );
    }

    private TutoringOfferResponse apply(TutoringOffer e, TutoringOfferReplaceRequest r) {
        if (!validator.validate(r).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid fields");
        }
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setTags(r.tags());
        e.setOwner(profiles.findById(r.ownerId()).orElseThrow(() -> missing("Owner")));

        return response(repo.saveAndFlush(e));
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest r) {
        return apply(new TutoringOffer(), new TutoringOfferReplaceRequest(
                r.title(),
                r.description(),
                r.tags(),
                r.ownerId()
        ));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return repo.findAll().stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return response(entity(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest r) {
        return apply(entity(id), r);
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest p) {
        TutoringOffer e = entity(id);
        return apply(e, new TutoringOfferReplaceRequest(
                p.getTitle() != null ? p.getTitle() : e.getTitle(),
                p.getDescription() != null ? p.getDescription() : e.getDescription(),
                p.getTags() != null ? p.getTags() : e.getTags(),
                p.getOwnerId() != null ? p.getOwnerId() : e.getOwner().getId()
        ));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag is required");
        }
        return repo.findDistinctByTag(tag.trim()).stream().map(this::response).toList();
    }

    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        if (!profiles.existsById(ownerId)) {
            throw missing("Owner");
        }
        return repo.findByOwner_Id(ownerId).stream().map(this::response).toList();
    }
}
