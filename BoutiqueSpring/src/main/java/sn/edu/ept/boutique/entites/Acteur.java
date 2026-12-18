package sn.edu.ept.boutique.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
public class Acteur extends EntiteBase {
    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String nom;

    @ManyToMany(mappedBy = "acteurs")
    private List<Film> films;
}
