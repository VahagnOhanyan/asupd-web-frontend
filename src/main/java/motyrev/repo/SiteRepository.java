package motyrev.repo;

import motyrev.domain.SiteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteRepository extends JpaRepository<SiteEntity, Integer> {
    SiteEntity findBySiteName(String siteName);

    boolean existsBySiteNameIgnoreCaseOrSiteCodeIgnoreCase(String siteName, String siteCode);
}