package motyrev.repo.view;

import motyrev.code.dto.resource_report.userstate.CollectionUserStateSumRequest;
import motyrev.domain.view.CollectionUserStateSumRequestLatestUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface CollectionUserStateSumRequestLatestUserRepository extends JpaRepository<CollectionUserStateSumRequestLatestUser, Long> {
    @Query("select new motyrev.code.dto.resource_report.userstate.CollectionUserStateSumRequestUserDto(c.totalIntensity) from CollectionUserStateSumRequestUser c " +
            "where c.userIdNumber = ?1 and c.stageTypeName in ?2 and c.dailyWorkDate between ?3 and ?4")
    List<CollectionUserStateSumRequest> findByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetween(String userIdNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}