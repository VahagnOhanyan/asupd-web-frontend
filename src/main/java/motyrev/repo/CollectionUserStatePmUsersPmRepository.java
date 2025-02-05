package motyrev.repo;

import motyrev.code.dto.CollectionUserStatePmUsersPmDto;
import motyrev.domain.CollectionUserStatePmUsersPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CollectionUserStatePmUsersPmRepository extends JpaRepository<CollectionUserStatePmUsersPm, Long> {
     @Query("select distinct new motyrev.code.dto.CollectionUserStatePmUsersPmDto(c.totalIntensity) from CollectionUserStatePmUsersPm c " +
            "where c.userIdNumber = ?1 and c.stageTypeName in ?2 and c.dailyWorkDate between ?3 and ?4 and c.userId = ?5")
    List<CollectionUserStatePmUsersPmDto> findDistinctByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetweenAndUserId(String userIdNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}