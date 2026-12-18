package sn.edu.ept.boutique.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Boutique extends EntiteBase {
    @Column(nullable = false, unique = true)
    private String nom;

    private String telephone;

    @Column(nullable = false, length = 3)
    private String devise = "XOF";

    @Embedded
    private Adresse adresse;
}
