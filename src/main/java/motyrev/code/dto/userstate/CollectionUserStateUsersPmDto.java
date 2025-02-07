package motyrev.code.dto.userstate;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class CollectionUserStateUsersPmDto {
    private String userIdNumber;
    private String userFullname;


}