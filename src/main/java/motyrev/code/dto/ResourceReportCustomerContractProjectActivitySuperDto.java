package motyrev.code.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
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
@AllArgsConstructor
@EqualsAndHashCode
public class ResourceReportCustomerContractProjectActivitySuperDto {
    private String customerName;
    private String contractNumber;
    private String projectName;
    private Integer projectId;
    private BigDecimal totalIntensity;


}