package motyrev.repo;

import motyrev.code.dto.resource_report.userstate.CollectionUserStateSumRequest;
import motyrev.domain.CollectionUserStateSumRequestUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface CollectionUserStateSumRequestUserRepository extends JpaRepository<CollectionUserStateSumRequestUser, Long> {
    @Query("select distinct c from CollectionUserStateSumRequestUser c " +
            "where c.userIdNumber = ?1 and c.stageTypeName in ?2 and c.dailyWorkDate between ?3 and ?4")
    List<CollectionUserStateSumRequest> findDistinctByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetween(String userIdNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}