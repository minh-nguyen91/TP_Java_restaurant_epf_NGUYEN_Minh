package fr.epf.restaurant.dto;

import java.util.List;

public class CreerCommandeClientRequest {
    private Long clientId;
    private List<LigneCommandeRequest> lignes;

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public static class LigneCommandeRequest {
        private Long platId;
        private Integer quantite;

        public Long getPlatId() {
            return platId;
        }
        public void setPlatId(Long platId) {
            this.platId = platId;
        }
        public Integer getQuantite() {
            return quantite;
        }
        public void setQuantite(Integer quantite) {
            this.quantite = quantite;
        }
    }

    public List<LigneCommandeRequest> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneCommandeRequest> lignes) {
        this.lignes = lignes;
    }
}
