package motyrev.domain.mview;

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

}