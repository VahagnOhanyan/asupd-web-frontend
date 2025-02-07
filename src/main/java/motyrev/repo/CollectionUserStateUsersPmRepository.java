package motyrev.repo;

import motyrev.code.dto.userstate.CollectionUserStateUsersPmDto;
import motyrev.domain.CollectionUserStateUsersPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface CollectionUserStateUsersPmRepository extends JpaRepository<CollectionUserStateUsersPm, Long> {

  @Query("select distinct new motyrev.code.dto.userstate.CollectionUserStateUsersPmDto(c.userIdNumber, c.userFullname) from CollectionUserStateUsersPm c " +
          "where c.userId = ?1 and c.dailyWorkDate between ?2 and ?3 or c.usUserId = ?4 and c.dailyWorkDate between ?5 and ?6")
  List<CollectionUserStateUsersPmDto> findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer usUserId, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);
}