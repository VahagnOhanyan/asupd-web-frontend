package motyrev.repo;

import motyrev.code.dto.ResourceReportActivityPmDto;
import motyrev.domain.CollectionWorkBookUserTask;
import motyrev.domain.ResourceReportActivityPm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ResourceReportActivityPmRepository extends JpaRepository<ResourceReportActivityPm, Long> {
    @Query("select distinct new motyrev.code.dto.ResourceReportActivityPmDto(r.userIdNumber, r.projectId, r.totalIntensity) from ResourceReportActivityPm r " +
            "where r.userId = ?1 and r.dailyWorkDate between ?2 and ?3 or r.pmUserId = ?4 and r.dailyWorkDate between ?5 and ?6")
    List<ResourceReportActivityPmDto> findDistinctByUserIdAndDailyWorkDateBetweenOrPmUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer pmUserId, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);
}