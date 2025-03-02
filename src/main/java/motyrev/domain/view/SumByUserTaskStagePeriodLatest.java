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
@Table(name = "sum_by_user_task_stage_period_latest")
public class SumByUserTaskStagePeriodLatest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "sum")
    private BigDecimal sum;

    @Column(name = "task_number")
    @Type(type = "org.hibernate.type.TextType")
    private String taskNumber;

    @Column(name = "stage_type_name")
    @Type(type = "org.hibernate.type.TextType")
    private String stageTypeName;

    @Column(name = "user_fullname")
    @Type(type = "org.hibernate.type.TextType")
    private String userFullname;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

}