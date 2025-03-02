package motyrev.repo.view;

import motyrev.code.dto.resource_report.userstate.CollectionUserStateSumProject;
import motyrev.domain.view.CollectionUserStateSumProjectLatestUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface CollectionUserStateSumProjectLatestUserRepository extends JpaRepository<CollectionUserStateSumProjectLatestUser, Long> {
    @Query("select new motyrev.code.dto.resource_report.userstate.CollectionUserStateSumProjectUserDto(c.totalIntensity)from CollectionUserStateSumProjectUser c " +
            "where c.userIdNumber = ?1 and c.stageTypeName in ?2 and c.dailyWorkDate between ?3 and ?4")
    List<CollectionUserStateSumProject> findByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetween(String userIdNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

}