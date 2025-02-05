package motyrev.repo;

import motyrev.code.dto.NonProjectIntensityDto;
import motyrev.domain.NonProjectIntensity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NonProjectIntensityRepository extends JpaRepository<NonProjectIntensity, Long> {
    @Query("select distinct new motyrev.code.dto.NonProjectIntensityDto(n.sum) from NonProjectIntensity n " +
            "where n.userIdNumber = ?1 and n.userStageTypeName in ?2 and n.dailyWorkDate between ?3 and ?4")
    List<NonProjectIntensityDto> findDistinctByUserIdNumberAndUserStageTypeNameInAndDailyWorkDateBetween(String userIdNumber, Collection<String> userStageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}