package motyrev.code.dto.resource_report.userstate;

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
@EqualsAndHashCode(callSuper = true)
public class CollectionUserStateUsersUserDto extends CollectionUserStateUsers {
    private String userIdNumber;
    private String userFullname;


}