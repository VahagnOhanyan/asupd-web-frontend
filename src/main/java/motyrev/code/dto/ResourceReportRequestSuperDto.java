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
public class ResourceReportRequestSuperDto {

    private LocalDate dailyWorkDate;
    private String customerName;
    private String contractNumber;
    private String requestNumber;
    private Integer requestId;
    private Integer sort;

}