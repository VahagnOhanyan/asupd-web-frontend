package motyrev.repo.view;

import motyrev.code.dto.resource_report.userstate.CollectionUserStateUsers;
import motyrev.domain.view.CollectionUserStateUsersLatestPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface CollectionUserStateUsersLatestPmRepository extends JpaRepository<CollectionUserStateUsersLatestPm, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.userstate.CollectionUserStateUsersPmDto(c.userIdNumber, c.userFullname) from CollectionUserStateUsersPm c " +
            "where c.userId = ?1 and c.dailyWorkDate between ?2 and ?3")
    List<CollectionUserStateUsers> findDistinctByUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}