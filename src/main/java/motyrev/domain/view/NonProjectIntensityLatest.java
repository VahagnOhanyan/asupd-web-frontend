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
@Table(name = "non_project_intensity_latest")
public class NonProjectIntensityLatest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "sum")
    private BigDecimal sum;

    @Column(name = "user_id_number")
    @Type(type = "org.hibernate.type.TextType")
    private String userIdNumber;

    @Column(name = "user_stage_type_name")
    @Type(type = "org.hibernate.type.TextType")
    private String userStageTypeName;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

}