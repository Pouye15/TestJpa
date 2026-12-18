package sn.edu.ept.boutique.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class Location extends EntiteBase {
    @Version
    private Integer version;

    @Column(nullable = false)
    private LocalDateTime dateLocation;

    private LocalDateTime dateRetourPrevue;

    private LocalDateTime dateRetour;

    @ManyToOne(optional = false)
    private Exemplaire exemplaire;

    @ManyToOne(optional = false)
    private Client client;

    @ManyToOne(optional = false)
    private Employe employe;
}
