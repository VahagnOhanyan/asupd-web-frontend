package motyrev.domain;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = "years_range")
public class YearsRangeEntity {
    @Id
    @Column(name = "years_range_id")
    private int yearId;
    @Column(name = "start_year")
    private String startYear;
    @Column(name = "current_year")
    private String year;

}