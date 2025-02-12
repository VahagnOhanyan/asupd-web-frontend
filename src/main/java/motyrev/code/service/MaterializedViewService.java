package motyrev.code.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MaterializedViewService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Transactional
    public void refreshMaterializedView(String viewName) {
         String sql = "REFRESH MATERIALIZED VIEW public." + viewName;
         jdbcTemplate.execute(sql);
    }
}
