package sn.edu.ept.boutique.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Exemplaire extends EntiteBase {
    @ManyToOne(optional = false)
    private Film film;

    @ManyToOne(optional = false)
    private Boutique boutique;

    private Boolean disponible = true;
}
