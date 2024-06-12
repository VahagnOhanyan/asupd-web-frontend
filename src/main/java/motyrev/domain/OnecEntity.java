package motyrev.domain;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = "onec")
public class OnecEntity {
    @EmbeddedId
    private OnecIdEntity id;
    @Basic
    @Column(name = "fullname")
    private String fullname;
    @Basic
    @Column(insertable = false, updatable = false)
    private String monthyear;
    @Basic
    @Column(name = "worked")
    private Double worked;
    @Basic
    @Column(name = "hospital")
    private Double hospital;
    @Basic
    @Column(name = "vacation")
    private Double vacation;
    @Basic
    @Column(name = "total")
    private double total;

}