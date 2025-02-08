package motyrev.code.dto.resource_report.userstate;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CollectionUserStateSumRequestUserDto extends CollectionUserStateSumRequest {
    private BigDecimal totalIntensity;
}
