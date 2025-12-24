package com.lobox.imdb.person.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "person",
        indexes = {
                @Index(name = "idx_person_nconst", columnList = "nconst"),
                @Index(name = "idx_person_isalive", columnList = "is_alive")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Person {

    @Id
    @Column(name = "nconst", nullable = false, length = 20)
    private String nconst;

    @Column(name = "primary_name")
    private String primaryName;

    @Column(name = "birth_year")
    private Integer birthYear;

    @Column(name = "death_year")
    private Integer deathYear;

    @Column(name = "is_alive")
    private Boolean isAlive;

    public void computeIsAlive() {
        this.isAlive = this.deathYear == null;
    }

}
