package motyrev.repo;

import motyrev.code.dto.resource_report.userstate.CollectionUserStateSumIntensitySuperDto;
import motyrev.domain.CollectionUserStateSumIntensitySuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface CollectionUserStateSumIntensitySuperRepository extends JpaRepository<CollectionUserStateSumIntensitySuper, Long> {

    @Query("select distinct new motyrev.code.dto.resource_report.userstate.CollectionUserStateSumIntensitySuperDto(c.totalIntensity) from CollectionUserStateSumIntensitySuper c " +
            "where c.userIdNumber = ?1 and c.userStageTypeName = ?2 and c.dailyWorkDate between ?3 and ?4")
    List<CollectionUserStateSumIntensitySuperDto> findDistinctByUserIdNumberAndUserStageTypeNameAndDailyWorkDateBetween(String userIdNumber, Collection<String> userStageTypeName, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}