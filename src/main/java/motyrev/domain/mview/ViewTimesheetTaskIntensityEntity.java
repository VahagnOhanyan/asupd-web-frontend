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
@Table(name = "view_timesheet_task_intensity")
public class ViewTimesheetTaskIntensityEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "user_id_number")
    @Type(type = "org.hibernate.type.TextType")
    private String userIdNumber;

    @Column(name = "task_number")
    @Type(type = "org.hibernate.type.TextType")
    private String taskNumber;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

    @Column(name = "stage_id")
    private Integer stageId;

    @Column(name = "stage_type_id")
    private Integer stageTypeId;

    @Column(name = "sum")
    private BigDecimal sum;

    @Column(name = "stage_daily_id")
    private Integer stageDailyId;

}