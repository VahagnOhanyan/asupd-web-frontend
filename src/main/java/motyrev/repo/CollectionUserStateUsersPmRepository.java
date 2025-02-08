package motyrev.repo;

import motyrev.code.dto.resource_report.userstate.CollectionUserStateUsers;
import motyrev.code.dto.resource_report.userstate.CollectionUserStateUsersPmDto;
import motyrev.domain.CollectionUserStateUsersPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface CollectionUserStateUsersPmRepository extends JpaRepository<CollectionUserStateUsersPm, Long> {


    @Query("select distinct new motyrev.code.dto.resource_report.userstate.CollectionUserStateUsersPmDto(c.userIdNumber, c.userFullname) from CollectionUserStateUsersPm c " +
            "where c.pmUserId = ?1 and c.dailyWorkDate between ?2 and ?3")
    List<CollectionUserStateUsers> findDistinctByPmUserIdAndDailyWorkDateBetween(Integer pmUserId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}