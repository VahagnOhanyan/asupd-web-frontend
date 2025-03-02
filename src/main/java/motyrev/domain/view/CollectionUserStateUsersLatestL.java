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
@Table(name = "collection_user_state_users_latest_ls")
public class CollectionUserStateUsersLatestL {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "user_id_number")
    @Type(type = "org.hibernate.type.TextType")
    private String userIdNumber;

    @Column(name = "user_fullname")
    @Type(type = "org.hibernate.type.TextType")
    private String userFullname;

    @Column(name = "daily_work_date")
    private LocalDate dailyWorkDate;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "us_user_id")
    private Integer usUserId;

}