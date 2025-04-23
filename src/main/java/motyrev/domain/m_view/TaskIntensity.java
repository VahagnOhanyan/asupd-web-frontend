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
@Table(name = "task_intensity")
public class TaskIntensity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "task_id")
    private Integer taskId;

    @Column(name = "total_intensity")
    private BigDecimal totalIntensity;

    @Column(name = "stage_type_name")
    @Type(type = "org.hibernate.type.TextType")
    private String stageTypeName;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

    @Column(name = "user_id")
    private Integer userId;

}