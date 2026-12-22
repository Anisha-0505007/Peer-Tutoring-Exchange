package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutoringOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * Spring Data JPA repository for {@link TutoringOffer} entities.
 */
public interface TutoringOfferRepository extends JpaRepository<TutoringOffer, Long> {

    /**
     * Returns distinct tutoring offers matching the given tag (case-insensitive).
     */
    @Query("select distinct e from TutoringOffer e join e.tags t where lower(t) = lower(:tag)")
    List<TutoringOffer> findDistinctByTag(@Param("tag") String tag);

    /**
     * Returns all tutoring offers owned by the profile with the given ID.
     */
    List<TutoringOffer> findByOwner_Id(Long ownerId);
}
