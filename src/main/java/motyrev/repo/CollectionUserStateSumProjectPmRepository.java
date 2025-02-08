package motyrev.repo;

import motyrev.code.dto.resource_report.userstate.CollectionUserStateSumProject;
import motyrev.code.dto.resource_report.userstate.CollectionUserStateSumProjectPmDto;
import motyrev.domain.CollectionUserStateSumProjectPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface CollectionUserStateSumProjectPmRepository extends JpaRepository<CollectionUserStateSumProjectPm, Long> {
     @Query("select distinct new motyrev.code.dto.resource_report.userstate.CollectionUserStateSumProjectPmDto(c.totalIntensity) from CollectionUserStateSumProjectPm c " +
            "where c.userIdNumber = ?1 and c.stageTypeName in ?2 and c.dailyWorkDate between ?3 and ?4 and c.userId = ?5")
    List<CollectionUserStateSumProject> findDistinctByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetweenAndUserId(String userIdNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}