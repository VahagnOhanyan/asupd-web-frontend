package motyrev.domain;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "request_view")
public class RequestViewEntity {
    @Id
    @Column(name = "row_number")
    private Long rowNumber;

    @Column(name = "task_number")
    @Type(type = "org.hibernate.type.TextType")
    private String taskNumber;

    @Column(name = "request_id")
    private Integer requestId;

    @Column(name = "task_name")
    @Type(type = "org.hibernate.type.TextType")
    private String taskName;

    @Column(name = "tech_act_number")
    @Type(type = "org.hibernate.type.TextType")
    private String techActNumber;

    @Column(name = "req_start")
    @Type(type = "org.hibernate.type.TextType")
    private String reqStart;

    @Column(name = "req_end")
    @Type(type = "org.hibernate.type.TextType")
    private String reqEnd;

    @Column(name = "min_start")
    @Type(type = "org.hibernate.type.TextType")
    private String minStart;

    @Column(name = "delta_start")
    private Integer deltaStart;

    @Column(name = "max_start")
    @Type(type = "org.hibernate.type.TextType")
    private String maxStart;

    @Column(name = "delta_end")
    private Integer deltaEnd;

    @Column(name = "status_name")
    @Type(type = "org.hibernate.type.TextType")
    private String statusName;

    @Column(name = "task_unit_plan")
    private BigDecimal taskUnitPlan;

    @Column(name = "task_unit_fact")
    private BigDecimal taskUnitFact;

    @Column(name = "vip")
    private BigDecimal vip;

    @Column(name = "task_pa_intensity")
    private BigDecimal taskPaIntensity;

    @Column(name = "task_tz_intensity")
    private BigDecimal taskTzIntensity;

    @Column(name = "kape")
    private BigDecimal kape;

    @Column(name = "sum")
    private BigDecimal sum;

    @Column(name = "outsource")
    private BigDecimal outsource;

    @Column(name = "effect")
    private BigDecimal effect;

    @Column(name = "delta")
    private BigDecimal delta;

}