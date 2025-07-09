package motyrev.domain.m_view;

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
@Table(name = "tasks_all_pm")
public class TasksAllPm {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "u_user_id")
    private Integer userId;

    @Column(name = "ute_user_id")
    private Integer uteUserId;

    @Column(name = "t_user_id")
    private Integer taskUserId;

    @Column(name = "task_id")
    private Integer taskId;

    @Column(name = "customer_name")
    @Type(type = "org.hibernate.type.TextType")
    private String customerName;

    @Column(name = "contract_number")
    @Type(type = "org.hibernate.type.TextType")
    private String contractNumber;

    @Column(name = "project_name")
    @Type(type = "org.hibernate.type.TextType")
    private String projectName;

    @Column(name = "request_number")
    @Type(type = "org.hibernate.type.TextType")
    private String requestNumber;

    @Column(name = "tech_act_number")
    @Type(type = "org.hibernate.type.TextType")
    private String techActNumber;

    @Column(name = "task_number")
    @Type(type = "org.hibernate.type.TextType")
    private String taskNumber;

    @Column(name = "task_name")
    @Type(type = "org.hibernate.type.TextType")
    private String taskName;

    @Column(name = "task_income_date")
    private LocalDate taskIncomeDate;

    @Column(name = "intensity")
    private BigDecimal intensity;

    @Column(name = "outsource")
    private BigDecimal outsource;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "task_pa_intensity")
    private BigDecimal taskPaIntensity;

    @Column(name = "task_tz_intensity")
    private BigDecimal taskTzIntensity;

    @Column(name = "task_uom_name")
    @Type(type = "org.hibernate.type.TextType")
    private String taskUomName;

    @Column(name = "task_unit_plan")
    private BigDecimal taskUnitPlan;

    @Column(name = "task_unit_fact")
    private BigDecimal taskUnitFact;

    @Column(name = "task_out")
    private Boolean taskOut;

    @Column(name = "status_name")
    @Type(type = "org.hibernate.type.TextType")
    private String statusName;

    @Column(name = "has_ind_plan")
    private Boolean hasIndPlan;

}