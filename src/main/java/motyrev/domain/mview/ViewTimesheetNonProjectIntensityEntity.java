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
@Table(name = "view_timesheet_non_project_intensity")
public class ViewTimesheetNonProjectIntensityEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "user_id_number")
    @Type(type = "org.hibernate.type.TextType")
    private String userIdNumber;

    @Column(name = "user_stage_id")
    private Integer userStageId;

    @Column(name = "user_stage_type_id")
    private Integer userStageTypeId;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

    @Column(name = "sum")
    private BigDecimal sum;

    @Column(name = "\"?column?\"")
    @Type(type = "org.hibernate.type.TextType")
    private String Column;

}