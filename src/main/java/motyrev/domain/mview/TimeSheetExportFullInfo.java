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
@Table(name = "time_sheet_export_full_info")
public class TimeSheetExportFullInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "request_number")
    @Type(type = "org.hibernate.type.TextType")
    private String requestNumber;

    @Column(name = "task_number")
    @Type(type = "org.hibernate.type.TextType")
    private String taskNumber;

    @Column(name = "total_intensity")
    private BigDecimal totalIntensity;

    @Column(name = "status_name")
    @Type(type = "org.hibernate.type.TextType")
    private String statusName;

    @Column(name = "full_info")
    @Type(type = "org.hibernate.type.TextType")
    private String fullInfo;

    @Column(name = "user_id_number")
    @Type(type = "org.hibernate.type.TextType")
    private String userIdNumber;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

}