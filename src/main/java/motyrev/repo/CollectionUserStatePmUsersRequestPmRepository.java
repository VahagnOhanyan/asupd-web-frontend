package motyrev.repo;

import motyrev.code.dto.CollectionUserStatePmUsersRequestPmDto;
import motyrev.domain.CollectionUserStatePmUsersRequestPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CollectionUserStatePmUsersRequestPmRepository extends JpaRepository<CollectionUserStatePmUsersRequestPm, Long> {

   @Query("select distinct new motyrev.code.dto.CollectionUserStatePmUsersRequestPmDto(c.totalIntensity) from CollectionUserStatePmUsersRequestPm c " +
           "where c.userIdNumber = ?1 and c.stageTypeName in ?2 and c.dailyWorkDate between ?3 and ?4 and c.userId = ?5")
   List<CollectionUserStatePmUsersRequestPmDto> findDistinctByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetweenAndUserId(String userIdNumber, Collection<String> stageTypeNames, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer userId);
}