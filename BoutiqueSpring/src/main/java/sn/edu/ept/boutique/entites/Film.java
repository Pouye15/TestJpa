package sn.edu.ept.boutique.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Entity
public class Film extends EntiteBase {
    @Column(nullable = false)
    private String titre;

    @Column(length = 2000)
    private String description;

    private Integer anneeSortie;

    private Integer dureeMinutes;

    @Column(nullable = false)
    private Integer dureeLocationJours = 3;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifLocation;

    @Column(precision = 10, scale = 2)
    private BigDecimal coutRemplacement;

    @Enumerated(EnumType.STRING)
    private Classification classification;

    @ManyToOne(optional = false)
    private Langue langue;

    @ManyToOne
    private Langue langueOriginale;

    @ManyToMany
    private List<Categorie> categories;

    @ManyToMany
    private List<Acteur> acteurs;
}
