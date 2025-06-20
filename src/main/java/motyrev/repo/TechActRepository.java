package motyrev.repo;

import motyrev.domain.ContractEntity;
import motyrev.domain.RequestEntity;
import motyrev.domain.StatusEntity;
import motyrev.domain.TechActEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

public interface TechActRepository extends JpaRepository<TechActEntity, Integer> {
    List<TechActEntity> findByParentContractId(ContractEntity parentContractId);
    List<TechActEntity> findByParentRequestIdOrderByTechActNumberAsc(RequestEntity parentRequestId);

    List<TechActEntity> findByParentContractIdAndParentRequestIdOrderByTechActNumberAsc(ContractEntity parentContractId, RequestEntity parentRequestId);

    @Transactional
    @Modifying
    @Query("update TechActEntity t set t.parentRequestId = ?1 where t.techActNumber = ?2")
    int updateParentRequestIdByTechActNumber(RequestEntity parentRequestId, String techActNumber);

    @Transactional
    @Modifying
    @Query("update TechActEntity t set t.intensity = ?1 where t.techActId = ?2")
    int updateIntensityByTechActId(Double intensity, int techActId);

    Optional<TechActEntity> findByTechActNumber(String techActNumber);

    boolean existsByTechActNumberIgnoreCase(String techActNumber);
}