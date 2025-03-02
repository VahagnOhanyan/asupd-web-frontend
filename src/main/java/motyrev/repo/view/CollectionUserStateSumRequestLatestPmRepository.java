package motyrev.repo.view;

import motyrev.code.dto.resource_report.userstate.CollectionUserStateSumRequest;
import motyrev.domain.view.CollectionUserStateSumRequestLatestPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface CollectionUserStateSumRequestLatestPmRepository extends JpaRepository<CollectionUserStateSumRequestLatestPm, Long> {
    @Query("select new motyrev.code.dto.resource_report.userstate.CollectionUserStateSumRequestPmDto(c.totalIntensity) from CollectionUserStateSumRequestPm c " +
            "where c.userIdNumber = ?1 and c.stageTypeName in ?2 and c.dailyWorkDate between ?3 and ?4 and c.userId = ?5")
    List<CollectionUserStateSumRequest> findByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetweenAndUserId(String userIdNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);

}