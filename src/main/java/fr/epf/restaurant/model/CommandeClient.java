package fr.epf.restaurant.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({ "id", "client", "dateCommande", "statut", "lignes" })
public class CommandeClient {
    private Long id;

    @JsonIgnore
    private Long clientId;

    private StatutCommandeClient statut;
    private LocalDateTime dateCommande;
    private Client client;
    private List<Map<String, Object>> lignes;

    public CommandeClient() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public StatutCommandeClient getStatut() {
        return statut;
    }

    public void setStatut(StatutCommandeClient statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(LocalDateTime dateCommande) {
        this.dateCommande = dateCommande;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public List<Map<String, Object>> getLignes() {
        return lignes;
    }

    public void setLignes(List<Map<String, Object>> lignes) {
        this.lignes = lignes;
    }
}