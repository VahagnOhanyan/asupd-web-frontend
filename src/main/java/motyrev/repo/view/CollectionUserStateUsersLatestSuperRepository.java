package motyrev.repo.view;

import motyrev.code.dto.resource_report.userstate.CollectionUserStateUsers;
import motyrev.domain.view.CollectionUserStateUsersLatestSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface CollectionUserStateUsersLatestSuperRepository extends JpaRepository<CollectionUserStateUsersLatestSuper, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.userstate.CollectionUserStateUsersSuperDto(c.userIdNumber, c.userFullname) from CollectionUserStateUsersSuper c where c.dailyWorkDate between ?1 and ?2")
    List<CollectionUserStateUsers> findDistinctByDailyWorkDateBetween(LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}