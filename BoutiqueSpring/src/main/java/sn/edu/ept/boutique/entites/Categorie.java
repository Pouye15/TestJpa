package sn.edu.ept.boutique.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Categorie extends EntiteBase {
    @Column(nullable = false, unique = true)
    private String nom;
}
