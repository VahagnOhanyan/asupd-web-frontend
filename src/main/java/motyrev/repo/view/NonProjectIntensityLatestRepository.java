package motyrev.repo.view;

import motyrev.code.dto.resource_report.userstate.NonProjectIntensityDto;
import motyrev.domain.view.NonProjectIntensityLatest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface NonProjectIntensityLatestRepository extends JpaRepository<NonProjectIntensityLatest, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.userstate.NonProjectIntensityDto(n.sum) from NonProjectIntensity n " +
            "where n.userIdNumber = ?1 and n.userStageTypeName in ?2 and n.dailyWorkDate between ?3 and ?4")
    List<NonProjectIntensityDto> findDistinctByUserIdNumberAndUserStageTypeNameInAndDailyWorkDateBetween(String userIdNumber, Collection<String> userStageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

}