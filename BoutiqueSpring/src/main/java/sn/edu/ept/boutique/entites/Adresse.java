package sn.edu.ept.boutique.entites;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class Adresse {
    private String rue;
    private String ville;
    private String codePostal;
    private String pays;
}
