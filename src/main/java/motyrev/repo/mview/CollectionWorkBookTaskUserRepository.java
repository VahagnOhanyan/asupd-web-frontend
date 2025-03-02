package motyrev.repo.mview;

import motyrev.code.dto.resource_report.workbook.task.CollectionWorkBookTask;
import motyrev.domain.mview.CollectionWorkBookTaskUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface CollectionWorkBookTaskUserRepository extends JpaRepository<CollectionWorkBookTaskUser, Long> {
    @Query("select distinct new motyrev.code.dto.resource_report.workbook.task.CollectionWorkBookTaskUserDto(c.customerName,c.requestNumber,c.techActNumber, c.taskNumber,c.taskPaIntensity,c.taskTzIntensity,c.taskUomName,c.taskUnitPlan,c.taskUnitFact,c.statusName,c.taskOut,c.projectName, c.contractNumber) from CollectionWorkBookTaskUser c " +
            "where c.contractNumber = ?1 and c.userFullname = ?2 and c.dailyWorkDate between ?3 and ?4")
    List<CollectionWorkBookTask> findDistinctByContractNumberAndUserFullnameAndDailyWorkDateBetween(String contractNumber, String userFullname, LocalDate dailyWorkDateStart, LocalDate dailyWorkDateEnd);
}