package motyrev.domain.view;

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
@Table(name = "collection_work_book_user_tasks_latest")
public class CollectionWorkBookUserTasksLatest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "user_id_number")
    @Type(type = "org.hibernate.type.TextType")
    private String userIdNumber;

    @Column(name = "user_fullname")
    @Type(type = "org.hibernate.type.TextType")
    private String userFullname;

    @Column(name = "customer_name")
    @Type(type = "org.hibernate.type.TextType")
    private String customerName;

    @Column(name = "request_number")
    @Type(type = "org.hibernate.type.TextType")
    private String requestNumber;

    @Column(name = "task_number")
    @Type(type = "org.hibernate.type.TextType")
    private String taskNumber;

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

    @Column(name = "status_name")
    @Type(type = "org.hibernate.type.TextType")
    private String statusName;

    @Column(name = "task_out")
    private Boolean taskOut;

    @Column(name = "project_name")
    @Type(type = "org.hibernate.type.TextType")
    private String projectName;

    @Column(name = "contract_number")
    @Type(type = "org.hibernate.type.TextType")
    private String contractNumber;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "us_user_id")
    private Integer usUserId;

}