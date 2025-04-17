package motyrev.domain.view;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "intensity_ratio")
public class IntensityRatio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "task_number")
    @Type(type = "org.hibernate.type.TextType")
    private String taskNumber;

    @Column(name = "intensity_ratio")
    private BigDecimal intensityRatio;

    @Column(name = "task_tz_intensity")
    private BigDecimal taskTzIntensity;

    @Column(name = "sum")
    private BigDecimal sum;

    @Column(name = "task_out")
    private Boolean taskOut;

    @Column(name = "task_pa_intensity")
    private BigDecimal taskPaIntensity;

}