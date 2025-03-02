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
@Table(name = "resource_report_activity_req_latest")
public class ResourceReportActivityReqLatest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "user_id_number")
    @Type(type = "org.hibernate.type.TextType")
    private String userIdNumber;

    @Column(name = "request_id")
    private Integer requestId;

    @Column(name = "total_intensity")
    private BigDecimal totalIntensity;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

    @Column(name = "user_fullname")
    @Type(type = "org.hibernate.type.TextType")
    private String userFullname;

}