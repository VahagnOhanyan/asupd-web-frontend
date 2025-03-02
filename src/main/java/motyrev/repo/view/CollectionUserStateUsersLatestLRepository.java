package motyrev.repo.view;

import motyrev.code.dto.resource_report.userstate.CollectionUserStateUsers;
import motyrev.domain.view.CollectionUserStateUsersLatestL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface CollectionUserStateUsersLatestLRepository extends JpaRepository<CollectionUserStateUsersLatestL, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.userstate.CollectionUserStateUsersLDto(c.userIdNumber, c.userFullname) from CollectionUserStateUsersL c " +
            "where c.userId = ?1 and c.dailyWorkDate between ?2 and ?3 or c.usUserId = ?4 and c.dailyWorkDate between ?5 and ?6")
    List<CollectionUserStateUsers> findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer usUserId, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);
}