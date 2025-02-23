package motyrev.code.service;

import motyrev.domain.MaterializedViewUpdate;
import motyrev.repo.MaterializedViewUpdateRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static motyrev.controllers.ContextController.*;

@Service
public class ScheduledTaskService {
    private final MaterializedViewService materializedViewService;
    private final MaterializedViewUpdateRepository materializedViewUpdateRepository;

    public ScheduledTaskService(MaterializedViewService materializedViewService, MaterializedViewUpdateRepository materializedViewUpdateRepository) {
        this.materializedViewService = materializedViewService;
        this.materializedViewUpdateRepository = materializedViewUpdateRepository;
    }

    // This method will run after 15 sec (15000 ms delay)
    // and then every 60 sec (60,000 milliseconds).
  //  @Scheduled(initialDelay = 15000, fixedDelay = 60000)
    public void runScheduledTask() {
 //       checkAndRefreshViews();

    }

    public void checkAndRefreshViews() {
        long start = System.currentTimeMillis();
        if (who != null && !materializedViewUpdateRepository.findByMaterializedViewName("report").isPresent()) {
            checkRefreshPolicy();
        } else {
            if (who != null) {
                Optional<MaterializedViewUpdate> report = materializedViewUpdateRepository.findByMaterializedViewName("report");
                if (report.isPresent()) {
                    OffsetDateTime updateDate = report.get().getUpdateDate();
                    OffsetDateTime now = OffsetDateTime.now();
                    Duration duration = Duration.between(updateDate, now);
                    if (duration.toMinutes() > 10) {
                        materializedViewUpdateRepository.delete(report.get());
                        checkRefreshPolicy();

                    }
                }
            }
        }
        System.out.println("Total Time: " + (double) (System.currentTimeMillis() - start) / 60000);
    }

    private void checkRefreshPolicy() {
        List<String> materializedViewNames;
        Optional<MaterializedViewUpdate> mvOpt = materializedViewUpdateRepository.findByMaterializedViewName("updated");
        if (!mvOpt.isPresent()) {
            materializedViewNames = getMaterializedViewNames();
            refresh(materializedViewNames);
        } else {
            OffsetDateTime updateDate = mvOpt.get().getUpdateDate();
            OffsetDateTime now = OffsetDateTime.now();
            Duration duration = Duration.between(updateDate, now);
            if (duration.toMinutes() > 10) {
                materializedViewUpdateRepository.delete(mvOpt.get());
                materializedViewNames = getMaterializedViewNames();
                refresh(materializedViewNames);

            }
        }
    }

    private static List<String> getMaterializedViewNames() {
        List<String> materializedViewNames;
        if (isSuperUser || isAdmin || isAUP) {
            materializedViewNames = Arrays.asList(
                    "resource_report_contract_customer_super",
                    "resource_report_project_super",
                    "resource_report_request_super",
                  /*  "resource_report_customer_contract_project_activity_super",
                    "resource_report_customer_contract_project_activity_req_super",*/
                  /*  "resource_report_approved_super",
                    "resource_report_approved_active_super",*/
                    "non_project_intensity",
                    "collection_user_state_users_super",
                    "collection_user_state_sum_intensity_super",
                    "collection_work_book_user_tasks",
                    "collection_work_book_task_super",
                    "sum_by_user_task_stage_period",
                    "collection_work_book_sum_intensity_super",
                    "cross_tab_time_sheet_project_export",
                    "cross_tab_time_sheet_non_project_export",
                    "intensity_ratio",
                    "time_sheet_export_full_info"

            );


        } else if (isManager) {
            materializedViewNames = Arrays.asList(
                    "resource_report_contract_customer_pm",
                    "resource_report_project_pm",
                    "resource_report_request_pm",
                    "resource_report_activity_pm",
                    "resource_report_activity_req_pm",
                   /* "resource_report_customer_contract_project_activity_pm",
                    "resource_report_customer_contract_project_activity_req_pm",*/
                    /*"resource_report_approved_pm",
                    "resource_report_approved_active_pm",*/
                    "non_project_intensity",
                    "collection_user_state_users_pm",
                    "collection_user_state_sum_project_pm",
                    "collection_user_state_sum_request_pm",
                    "collection_user_state_sum_intensity_super",
                    "collection_work_book_task_super",
                    "collection_work_book_user_tasks",
                    "sum_by_user_task_stage_period",
                    "collection_work_book_sum_intensity_super",
                    "cross_tab_time_sheet_project_export",
                    "cross_tab_time_sheet_non_project_export",
                    "intensity_ratio",
                    "time_sheet_export_full_info"
            );


        } else if (isDepartmentHead || isLeadSpecialist) {
            materializedViewNames = Arrays.asList(
                    "resource_report_contract_customer_ls",
                    "resource_report_project_ls",
                    "resource_report_request_ls",
                   /* "resource_report_customer_contract_project_activity_ls",
                    "resource_report_customer_contract_project_activity_req_ls",*/
                    /*"resource_report_approved_ls",
                    "resource_report_approved_active_ls",*/
                    "non_project_intensity",
                    "collection_user_state_users_ls",
                    "collection_user_state_sum_intensity_super",
                    "collection_work_book_task_super",
                    "collection_work_book_user_tasks",
                    "sum_by_user_task_stage_period",
                    "collection_work_book_sum_intensity_super",
                    "cross_tab_time_sheet_project_export",
                    "cross_tab_time_sheet_non_project_export",
                    "intensity_ratio",
                    "time_sheet_export_full_info"
            );
        } else {
            materializedViewNames = Arrays.asList(
                    "resource_report_contract_customer_user",
                    "resource_report_project_user",
                    "resource_report_request_user",
                    "resource_report_activity",
                    "resource_report_activity_req",
                   /* "resource_report_customer_contract_project_activity_user",
                    "resource_report_customer_contract_project_activity_req_user",*/
                    "non_project_intensity",
                    "collection_user_state_users_user",
                    "collection_user_state_sum_project_user",
                    "collection_user_state_sum_request_user",
                    "collection_user_state_sum_intensity_super",
                    "collection_work_book_task_super",
                    "collection_work_book_user_tasks",
                    "sum_by_user_task_stage_period",
                    "collection_work_book_sum_intensity_super",
                    "cross_tab_time_sheet_project_export",
                    "cross_tab_time_sheet_non_project_export",
                    "intensity_ratio",
                    "time_sheet_export_full_info"
            );

        }
        return materializedViewNames;
    }

    private void refresh(List<String> materializedViewNames) {
        MaterializedViewUpdate materializedViewUpdateNew = new MaterializedViewUpdate();
        materializedViewUpdateNew.setMaterializedViewName("updated");
        materializedViewUpdateNew.setUpdateDate(OffsetDateTime.now());
        materializedViewUpdateRepository.save(materializedViewUpdateNew);
        for (String viewName : materializedViewNames) {
            Optional<MaterializedViewUpdate> mvOpt = materializedViewUpdateRepository.findByMaterializedViewName("report");
            if (!mvOpt.isPresent()) {
                System.out.println(viewName + "  Refreshing...");
                long startRefresh = System.currentTimeMillis();
                materializedViewService.refreshMaterializedView(viewName);
                System.out.println("Time for : " + viewName + " :" + (double) (System.currentTimeMillis() - startRefresh) / 60000);
            } else {
                System.out.println("break");
                break;
            }
        }
        materializedViewUpdateRepository.delete(materializedViewUpdateNew);
    }

}
