package motyrev.repo.view;

import motyrev.code.dto.resource_report.workbook.task.CollectionWorkBookTask;
import motyrev.domain.view.CollectionWorkBookTaskLatestL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface CollectionWorkBookTaskLatestLRepository extends JpaRepository<CollectionWorkBookTaskLatestL, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.workbook.task.CollectionWorkBookTaskLDto(c.customerName,c.requestNumber,c.techActNumber, c.taskNumber,c.taskPaIntensity,c.taskTzIntensity,c.taskUomName,c.taskUnitPlan,c.taskUnitFact,c.statusName,c.taskOut,c.projectName, c.contractNumber) from CollectionWorkBookTaskL c " +
            "where c.contractNumber = ?1 and c.userId = ?2 and c.dailyWorkDate between ?3 and ?4 or c.contractNumber = ?5 and c.usUserId = ?6 and c.dailyWorkDate between ?7 and ?8")
    List<CollectionWorkBookTask> findDistinctByContractNumberAndUserIdAndDailyWorkDateBetweenOrContractNumberAndUsUserIdAndDailyWorkDateBetween(String contractNumber, Integer userId, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd, String contractNumber1, Integer usUserId, LocalDate dailyWorkDateStart1, LocalDate dailyWorkDateEnd1);

}