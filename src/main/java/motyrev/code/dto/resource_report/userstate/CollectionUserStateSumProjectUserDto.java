package motyrev.code.dto.resource_report.userstate;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CollectionUserStateSumProjectUserDto extends CollectionUserStateSumProject {
    private BigDecimal totalIntensity;


}