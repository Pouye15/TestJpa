package sn.edu.ept.boutique.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Client extends EntiteBase {
    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String nom;

    @Column(unique = true)
    private String email;

    private String telephone;

    private Boolean actif = true;

    @Embedded
    private Adresse adresse;

    @ManyToOne(optional = false)
    private Boutique boutique;
}
