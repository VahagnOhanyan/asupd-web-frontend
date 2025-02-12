package motyrev.code.service;

import motyrev.domain.MaterializedViewUpdate;
import motyrev.repo.MaterializedViewUpdateRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static motyrev.controllers.ContextController.*;
import static motyrev.controllers.ContextController.isAUP;

@Service
public class ScheduledTaskService {
    private final MaterializedViewService materializedViewService;
    private final MaterializedViewUpdateRepository materializedViewUpdateRepository;

    public ScheduledTaskService(MaterializedViewService materializedViewService, MaterializedViewUpdateRepository materializedViewUpdateRepository) {
        this.materializedViewService = materializedViewService;
        this.materializedViewUpdateRepository = materializedViewUpdateRepository;
    }

    // This method will run after 5 sec (5000 ms delay)
    // and then every 30 minutes (1,800,000 milliseconds).
    @Scheduled(initialDelay = 600000, fixedDelay = 600000)
    public void runScheduledTask() {
       // checkAndRefreshViews();

    }

    public void checkAndRefreshViews() {
        List<String> materializedViewNames = new ArrayList<>();
        if (isSuperUser || isAdmin || isAUP) {
            materializedViewNames = Arrays.asList(
                    "resource_report_contract_customer_super",
                    "resource_report_project_super",
                    "resource_report_request_super",
                    "resource_report_customer_contract_project_activity_super",
                    "resource_report_customer_contract_project_activity_req_super",
                    "resource_report_approved_super",
                    "resource_report_approved_active_super",
                    "non_project_intensity",
                    "collection_user_state_users_super",
                    "collection_user_state_sum_intensity_super",
                    "collection_work_book_user_tasks",
                    "collection_work_book_task_super",
                    "sum_by_user_task_stage_period",
                    "collection_work_book_sum_intensity_super"
            );


        } else if (isManager) {
            materializedViewNames = Arrays.asList(
                    "resource_report_contract_customer_pm",
                    "resource_report_project_pm",
                    "resource_report_request_pm",
                    "resource_report_activity_pm",
                    "resource_report_activity_req_pm",
                    "resource_report_customer_contract_project_activity_pm",
                    "resource_report_customer_contract_project_activity_req_pm",
                    "resource_report_approved_pm",
                    "resource_report_approved_active_pm",
                    "non_project_intensity",
                    "collection_user_state_users_pm",
                    "collection_user_state_sum_project_pm",
                    "collection_user_state_sum_request_pm",
                    "collection_user_state_sum_intensity_super",
                    "collection_work_book_task_super",
                    "collection_work_book_user_tasks",
                    "sum_by_user_task_stage_period",
                    "collection_work_book_sum_intensity_super"
            );


        } else if (isDepartmentHead || isLeadSpecialist) {
            materializedViewNames = Arrays.asList(
                    "resource_report_contract_customer_ls",
                    "resource_report_project_ls",
                    "resource_report_request_ls",
                    "resource_report_customer_contract_project_activity_ls",
                    "resource_report_customer_contract_project_activity_req_ls",
                    "resource_report_approved_ls",
                    "resource_report_approved_active_ls",
                    "non_project_intensity",
                    "collection_user_state_users_ls",
                    "collection_user_state_sum_intensity_super",
                    "collection_work_book_task_super",
                    "collection_work_book_user_tasks",
                    "sum_by_user_task_stage_period",
                    "collection_work_book_sum_intensity_super"
            );
        } else {
            materializedViewNames = Arrays.asList(
                    "resource_report_contract_customer_user",
                    "resource_report_project_user",
                    "resource_report_request_user",
                    "resource_report_activity",
                    "resource_report_activity_req",
                    "resource_report_customer_contract_project_activity_user",
                    "resource_report_customer_contract_project_activity_req_user",
                    "non_project_intensity",
                    "collection_user_state_users_user",
                    "collection_user_state_sum_project_user",
                    "collection_user_state_sum_request_user",
                    "collection_user_state_sum_intensity_super",
                    "collection_work_book_task_super",
                    "collection_work_book_user_tasks",
                    "sum_by_user_task_stage_period",
                    "collection_work_book_sum_intensity_super"
            );

        }
        // For each materialized view name, check if it needs to be refreshed
        for (String viewName : materializedViewNames) {
            Optional<MaterializedViewUpdate> mvOpt = materializedViewUpdateRepository.findByMaterializedViewName(viewName);
            if (mvOpt.isPresent()) {
                System.out.println("exists");
                MaterializedViewUpdate materializedViewUpdate = mvOpt.get();
                OffsetDateTime updateDate = materializedViewUpdate.getUpdateDate();
                OffsetDateTime now = OffsetDateTime.now();

                // Calculate the duration between the update date and now
                Duration duration = Duration.between(updateDate, now);

                // Check if more than 30 minutes have passed
                if (duration.toMinutes() > 30) {
                    System.out.println(viewName + " is older than 30 minutes. Refreshing view...");
                    materializedViewService.refreshMaterializedView(viewName);
                    materializedViewUpdate.setUpdateDate(OffsetDateTime.now());
                    materializedViewUpdateRepository.save(materializedViewUpdate);
                } else {
                    System.out.println(viewName + " is fresh. No refresh needed.");
                }
            } else {
                System.out.println("No update record found for " + viewName);
                materializedViewService.refreshMaterializedView(viewName);
                MaterializedViewUpdate materializedViewUpdateNew = new MaterializedViewUpdate();
                materializedViewUpdateNew.setMaterializedViewName(viewName);
                materializedViewUpdateNew.setUpdateDate(OffsetDateTime.now());
                materializedViewUpdateRepository.save(materializedViewUpdateNew);
            }
        }
    }
}
