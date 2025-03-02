package motyrev.domain.mview;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.time.LocalDate;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "resource_report_approved_ls")
public class ResourceReportApprovedL {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "user_fullname")
    @Type(type = "org.hibernate.type.TextType")
    private String userFullname;

    @Column(name = "work_month_year")
    @Type(type = "org.hibernate.type.TextType")
    private String workMonthYear;

    @Column(name = "sheet_month")
    @Type(type = "org.hibernate.type.TextType")
    private String sheetMonth;

    @Column(name = "sheet_year")
    @Type(type = "org.hibernate.type.TextType")
    private String sheetYear;

    @Column(name = "lead_approve")
    private Boolean leadApprove;

    @Column(name = "dep_head_approve")
    private Boolean depHeadApprove;

    @Column(name = "manager_approve")
    private Boolean managerApprove;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "us_user_id")
    private Integer usUserId;

}