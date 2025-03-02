package motyrev.repo.view;

import motyrev.code.dto.resource_report.userstate.CollectionUserStateUsers;
import motyrev.domain.view.CollectionUserStateUsersLatestUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface CollectionUserStateUsersLatestUserRepository extends JpaRepository<CollectionUserStateUsersLatestUser, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.userstate.CollectionUserStateUsersUserDto(c.userIdNumber, c.userFullname) from CollectionUserStateUsersUser c " +
            "where c.userId = ?1 and c.dailyWorkDate between ?2 and ?3")
    List<CollectionUserStateUsers> findDistinctByUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}