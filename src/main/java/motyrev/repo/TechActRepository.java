package motyrev.repo;

import motyrev.domain.RequestEntity;
import motyrev.domain.StatusEntity;
import motyrev.domain.TechActEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;

public interface TechActRepository extends JpaRepository<TechActEntity, Integer> {
    @Transactional
    @Modifying
    @Query("update TechActEntity t set t.intensity = ?1 where t.techActId = ?2")
    int updateIntensityByTechActId(Integer intensity, int techActId);

    TechActEntity findByTechActId(int techActId);
}