package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import jakarta.validation.Validator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Business logic for creating, retrieving, updating, and searching tutor profiles.
 */
@Service
@Transactional
public class TutorProfileService {

    private final TutorProfileRepository repo;
    private final Validator validator;

    public TutorProfileService(TutorProfileRepository repo, Validator validator) {
        this.repo = repo;
        this.validator = validator;
    }

    private static ResponseStatusException missing(String resource) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, resource + " not found");
    }

    private TutorProfile entity(Long id) {
        return repo.findById(id).orElseThrow(() -> missing("Record"));
    }

    private TutorProfileResponse response(TutorProfile e) {
        return new TutorProfileResponse(
                e.getId(),
                e.getName(),
                e.getEmail(),
                e.getDescription(),
                Set.copyOf(e.getTags())
        );
    }

    private TutorProfileResponse apply(TutorProfile e, TutorProfileReplaceRequest r) {
        if (!validator.validate(r).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid fields");
        }
        repo.findByEmailIgnoreCase(r.email().trim()).ifPresent(existing -> {
            if (!Objects.equals(existing.getId(), e.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
            }
        });
        e.setName(r.name());
        e.setEmail(r.email().trim().toLowerCase(Locale.ROOT));
        e.setDescription(r.description());
        e.setTags(r.tags());

        try {
            return response(repo.saveAndFlush(e));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists", ex);
        }
    }

    public TutorProfileResponse create(TutorProfileCreateRequest r) {
        return apply(new TutorProfile(), new TutorProfileReplaceRequest(r.name(), r.email(), r.description(), r.tags()));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return repo.findAll().stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return response(entity(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest r) {
        return apply(entity(id), r);
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest p) {
        TutorProfile e = entity(id);
        return apply(e, new TutorProfileReplaceRequest(
                p.getName() != null ? p.getName() : e.getName(),
                p.getEmail() != null ? p.getEmail() : e.getEmail(),
                p.getDescription() != null ? p.getDescription() : e.getDescription(),
                p.getTags() != null ? p.getTags() : e.getTags()
        ));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag is required");
        }
        return repo.findDistinctByTag(tag.trim()).stream().map(this::response).toList();
    }
}
