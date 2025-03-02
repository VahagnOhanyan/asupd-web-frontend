package motyrev.repo.view;

import motyrev.code.dto.resource_report.workbook.CollectionWorkBookUserTaskDto;
import motyrev.domain.view.CollectionWorkBookUserTasksLatest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface CollectionWorkBookUserTasksLatestRepository extends JpaRepository<CollectionWorkBookUserTasksLatest, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.workbook.CollectionWorkBookUserTaskDto(c.userIdNumber," +
            "c.userFullname, c.customerName,c.requestNumber,c.taskNumber,c.taskPaIntensity,c.taskTzIntensity,c.taskUomName,c.taskUnitPlan,c.taskUnitFact,c.statusName,c.taskOut,c.projectName, c.contractNumber) from CollectionWorkBookUserTask c " +
            "where c.userId = ?1 and c.dailyWorkDate between ?2 and ?3 or c.usUserId = ?4 and c.dailyWorkDate between ?5 and ?6")
    List<CollectionWorkBookUserTaskDto> findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, Integer usUserId, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);

    @Query("select distinct new motyrev.code.dto.resource_report.workbook.CollectionWorkBookUserTaskDto(c.userIdNumber," +
            "c.userFullname, c.customerName,c.requestNumber,c.taskNumber,c.taskPaIntensity,c.taskTzIntensity,c.taskUomName,c.taskUnitPlan,c.taskUnitFact,c.statusName,c.taskOut,c.projectName, c.contractNumber) from CollectionWorkBookUserTask c " +
            "where c.taskNumber in ?1 and c.dailyWorkDate between ?2 and ?3")
    List<CollectionWorkBookUserTaskDto> findDistinctByTaskNumberInAndDailyWorkDateBetween(Collection<String> taskNumbers, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

}