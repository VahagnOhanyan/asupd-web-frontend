package motyrev.code.service;

import motyrev.domain.MaterializedViewUpdate;
import motyrev.repo.MaterializedViewUpdateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static motyrev.controllers.ContextController.*;

@Service
public class MaterializedViewService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private MaterializedViewUpdateRepository materializedViewUpdateRepository;

    @Transactional
    public void refreshMaterializedViews() {
        Map<String, String> viewsMap = new LinkedHashMap<>();

        // Define the materialized views based on the user roles
        if (isSuperUser || isAdmin || isAUP) {
            viewsMap.put("refresh_materialized_views_super", "SELECT refresh_materialized_views_super()");
        } else if (isManager) {
            viewsMap.put("refresh_materialized_views_pm", "SELECT refresh_materialized_views_pm()");
        } else if (isDepartmentHead || isLeadSpecialist) {
            viewsMap.put("refresh_materialized_views_ls", "SELECT refresh_materialized_views_ls()");
        } else {
            viewsMap.put("refresh_materialized_views_user", "SELECT refresh_materialized_views_user()");
        }

        // Add common views
        if (!isManager) {
            viewsMap.put("refresh_materialized_views", "SELECT refresh_materialized_views()");
        }
        if (isManager) {
            refreshMaterializedView("collection_work_book_task_super");
            refreshMaterializedView("collection_work_book_sum_intensity_user");
        }
        viewsMap.put("refresh_materialized_views_common", "SELECT refresh_materialized_views_common()");

        // Iterate through the map and execute refresh if needed
        viewsMap.forEach(this::refreshMaterializedViewIfNeeded);
    }

    /**
     * Helper method to refresh materialized view if the update date is before today.
     *
     * @param viewName the name of the materialized view
     * @param query    the SQL query to refresh the view
     */
    @Transactional
    public void refreshMaterializedViewIfNeeded(String viewName, String query) {

        try {
            Optional<MaterializedViewUpdate> views = materializedViewUpdateRepository.findByMaterializedViews(viewName);
            if (views.isPresent()) {
                MaterializedViewUpdate view = views.get();
                OffsetDateTime updateDate = view.getUpdateDate();
                System.out.println("updateDate: " + updateDate.toString());
                if (updateDate.toLocalDate().isBefore(LocalDate.now())) {
                    view.setUpdateDate(OffsetDateTime.now());
                    materializedViewUpdateRepository.save(view);
                    System.out.println("save");
                    jdbcTemplate.execute(query);
                    System.out.printf("Refreshed %s%n", viewName);
                }
            }
        } catch (Exception e) {
            System.out.printf("locked %s%n", viewName);
        }
    }


    @Transactional
    public void refreshMaterializedView(String viewName) {
        String sql = "REFRESH MATERIALIZED VIEW public." + viewName;
        jdbcTemplate.execute(sql);
    }
}
