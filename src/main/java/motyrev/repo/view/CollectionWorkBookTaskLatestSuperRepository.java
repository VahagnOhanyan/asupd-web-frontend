package motyrev.repo.view;

import motyrev.code.dto.resource_report.workbook.task.CollectionWorkBookTask;
import motyrev.domain.view.CollectionWorkBookTaskLatestSuper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface CollectionWorkBookTaskLatestSuperRepository extends JpaRepository<CollectionWorkBookTaskLatestSuper, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.workbook.task.CollectionWorkBookTaskSuperDto(c.customerName,c.requestNumber,c.techActNumber, c.taskNumber,c.taskPaIntensity,c.taskTzIntensity,c.taskUomName,c.taskUnitPlan,c.taskUnitFact,c.statusName,c.taskOut,c.projectName, c.contractNumber) from CollectionWorkBookTaskSuper c " +
            "where c.contractNumber = ?1 and c.dailyWorkDate between ?2 and ?3")
    List<CollectionWorkBookTask> findDistinctByContractNumberAndDailyWorkDateBetween(String contractNumber, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);

}