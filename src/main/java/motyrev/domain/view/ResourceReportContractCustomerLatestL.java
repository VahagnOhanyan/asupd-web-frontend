package motyrev.domain.view;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.time.LocalDate;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "resource_report_contract_customer_latest_ls")
public class ResourceReportContractCustomerLatestL {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "contract_number")
    @Type(type = "org.hibernate.type.TextType")
    private String contractNumber;

    @Column(name = "customer_name")
    @Type(type = "org.hibernate.type.TextType")
    private String customerName;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "user_id_us")
    private Integer userIdUs;

}