package motyrev.domain.view;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import javax.persistence.*;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "view_timesheet_view")
public class ViewTimesheetViewEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "view_timesheet_view_gen")
    @SequenceGenerator(name = "view_timesheet_view_gen", sequenceName = "view_timesheet_view_seq")
    @Column(name = "id", nullable = false)
    private Long id;

//TODO [Reverse Engineering] generate columns from DB
}