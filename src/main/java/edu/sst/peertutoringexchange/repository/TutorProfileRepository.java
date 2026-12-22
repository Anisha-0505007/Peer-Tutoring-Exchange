package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link TutorProfile} entities.
 */
public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {

    /**
     * Returns distinct tutor profiles matching the given tag (case-insensitive).
     */
    @Query("select distinct e from TutorProfile e join e.tags t where lower(t) = lower(:tag)")
    List<TutorProfile> findDistinctByTag(@Param("tag") String tag);

    /**
     * Looks up a tutor profile by contact email (case-insensitive).
     */
    Optional<TutorProfile> findByEmailIgnoreCase(String email);
}
