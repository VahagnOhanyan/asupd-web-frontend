package motyrev.domain.mview;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "resource_report_customer_contract_project_activity_ls")
public class ResourceReportCustomerContractProjectActivityL {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "customer_name")
    @Type(type = "org.hibernate.type.TextType")
    private String customerName;

    @Column(name = "contract_number")
    @Type(type = "org.hibernate.type.TextType")
    private String contractNumber;

    @Column(name = "project_name")
    @Type(type = "org.hibernate.type.TextType")
    private String projectName;

    @Column(name = "project_id")
    private Integer projectId;

    @Column(name = "total_intensity")
    private BigDecimal totalIntensity;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "user_id_us")
    private Integer userIdUs;

}