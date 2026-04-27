package fr.epf.restaurant.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({ "id", "fournisseur", "dateCommande", "statut", "lignes" })
public class CommandeFournisseur {
    private Long id;

    @JsonIgnore // Masque fournisseurId dans le JSON final
    private Long fournisseurId;

    private LocalDateTime dateCommande;
    private StatutCommandeFournisseur statut;
    private Fournisseur fournisseur;
    private List<Map<String, Object>> lignes;

    public CommandeFournisseur() {}

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Long getFournisseurId() {
        return fournisseurId;
    }
    public void setFournisseurId(Long fournisseurId) {
        this.fournisseurId = fournisseurId;
    }

    public LocalDateTime getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(LocalDateTime dateCommande) {
        this.dateCommande = dateCommande;
    }

    public StatutCommandeFournisseur getStatut() {
        return statut;
    }

    public void setStatut(StatutCommandeFournisseur statut) {
        this.statut = statut;
    }

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    public void setFournisseur(Fournisseur fournisseur) {
        this.fournisseur = fournisseur;
    }

    public List<Map<String, Object>> getLignes() {
        return lignes;
    }

    public void setLignes(List<Map<String, Object>> lignes) {
        this.lignes = lignes;
    }
}