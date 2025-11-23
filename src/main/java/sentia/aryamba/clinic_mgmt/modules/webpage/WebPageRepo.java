package sentia.aryamba.clinic_mgmt.modules.webpage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WebPageRepo extends JpaRepository<WebPageEntity, Long> {
    Optional<WebPageEntity> findByFacilityIdAndWebpageId(Long facilityId, Long webpageId);
    boolean existsByFacilityIdAndWebpageSlug(Long facilityId, String webpageSlug);
    boolean existsByFacilityIdAndWebpageSlugAndWebpageIdNot(Long facilityId, String webpageSlug, Long webpageId);
    Optional<WebPageEntity> findByFacilityIdAndWebpageSlug(Long facilityId, String webpageSlug);

    List<WebPageEntity> findAllByFacilityIdAndWebpageSlugIn(Long facilityId, List<String> slugs);
}
