package fr.epf.restaurant.dto;

import java.util.List;

public class CreerCommandeFournisseurRequest {
    private Long fournisseurId;
    private List<LigneFournisseurRequest> lignes;

    public Long getFournisseurId() {
        return fournisseurId;
    }

    public void setFournisseurId(Long fournisseurId) {
        this.fournisseurId = fournisseurId;
    }

    public static class LigneFournisseurRequest {
        private Long ingredientId;
        private Integer quantite;
        private Double prixUnitaire;

        public Long getIngredientId() {
            return ingredientId;
        }
        public void setIngredientId(Long ingredientId) {
            this.ingredientId = ingredientId;
        }
        public Integer getQuantite() {
            return quantite;
        }
        public void setQuantite(Integer quantite) {
            this.quantite = quantite;
        }
        public Double getPrixUnitaire() {
            return prixUnitaire;
        }
        public void setPrixUnitaire(Double prixUnitaire) {
            this.prixUnitaire = prixUnitaire;
        }
    }

    public List<LigneFournisseurRequest> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneFournisseurRequest> lignes) {
        this.lignes = lignes;
    }
}
