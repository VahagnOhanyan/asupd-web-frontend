package motyrev.code.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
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
@AllArgsConstructor
@EqualsAndHashCode
public class ResourceReportApprovedSuperDto {
    private String userFullname;
    private String workMonthYear;
    private String sheetMonth;
    private String sheetYear;
    private Boolean leadApprove;
    private Boolean depHeadApprove;
    private Boolean managerApprove;

}