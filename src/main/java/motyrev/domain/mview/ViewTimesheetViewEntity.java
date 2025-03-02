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
@Table(name = "view_timesheet_view")
public class ViewTimesheetViewEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "view_timesheet_view_gen")
    @SequenceGenerator(name = "view_timesheet_view_gen", sequenceName = "view_timesheet_view_seq")
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "stage_id")
    private Integer stageId;

    @Column(name = "task_number")
    @Type(type = "org.hibernate.type.TextType")
    private String taskNumber;

    @Column(name = "stage_type_name")
    @Type(type = "org.hibernate.type.TextType")
    private String stageTypeName;

    @Column(name = "stage_note")
    @Type(type = "org.hibernate.type.TextType")
    private String stageNote;

    @Column(name = "user_id_number")
    @Type(type = "org.hibernate.type.TextType")
    private String userIdNumber;

    @Column(name = "daily_work_date")
    @Type(type = "org.hibernate.type.TextType")
    private String dailyWorkDate;

    @Column(name = "day1")
    private BigDecimal day1;

    @Column(name = "day2")
    private BigDecimal day2;

    @Column(name = "day3")
    private BigDecimal day3;

    @Column(name = "day4")
    private BigDecimal day4;

    @Column(name = "day5")
    private BigDecimal day5;

    @Column(name = "day6")
    private BigDecimal day6;

    @Column(name = "day7")
    private BigDecimal day7;

    @Column(name = "day8")
    private BigDecimal day8;

    @Column(name = "day9")
    private BigDecimal day9;

    @Column(name = "day10")
    private BigDecimal day10;

    @Column(name = "day11")
    private BigDecimal day11;

    @Column(name = "day12")
    private BigDecimal day12;

    @Column(name = "day13")
    private BigDecimal day13;

    @Column(name = "day14")
    private BigDecimal day14;

    @Column(name = "day15")
    private BigDecimal day15;

    @Column(name = "day16")
    private BigDecimal day16;

    @Column(name = "day17")
    private BigDecimal day17;

    @Column(name = "day18")
    private BigDecimal day18;

    @Column(name = "day19")
    private BigDecimal day19;

    @Column(name = "day20")
    private BigDecimal day20;

    @Column(name = "day21")
    private BigDecimal day21;

    @Column(name = "day22")
    private BigDecimal day22;

    @Column(name = "day23")
    private BigDecimal day23;

    @Column(name = "day24")
    private BigDecimal day24;

    @Column(name = "day25")
    private BigDecimal day25;

    @Column(name = "day26")
    private BigDecimal day26;

    @Column(name = "day27")
    private BigDecimal day27;

    @Column(name = "day28")
    private BigDecimal day28;

    @Column(name = "day29")
    private BigDecimal day29;

    @Column(name = "day30")
    private BigDecimal day30;

    @Column(name = "day31")
    private BigDecimal day31;

//TODO [Reverse Engineering] generate columns from DB
}