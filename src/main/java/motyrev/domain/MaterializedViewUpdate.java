package motyrev.domain;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "materialized_view_update")
public class MaterializedViewUpdate {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "materialized_view_update_id_gen")
    @SequenceGenerator(name = "materialized_view_update_id_gen", sequenceName = "materialized_view_update_id_seq", allocationSize = 1)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "materialized_view_name", nullable = false)
    @Type(type = "org.hibernate.type.TextType")
    private String materializedViewName;

    @Column(name = "update_date", nullable = false)
    private OffsetDateTime updateDate;

}