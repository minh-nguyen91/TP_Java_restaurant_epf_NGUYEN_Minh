package fr.epf.restaurant.dto;

public class RecommandationDto {

    // Noms exacts exigés par le frontend Angular
    private Long fournisseurId;
    private String fournisseurNom;
    private Double prixUnitaire;
    private Integer quantiteRecommandee;

    public RecommandationDto() {}

    // Le constructeur à 4 paramètres attendu par le StockService
    public RecommandationDto(
        Long fournisseurId,
        String fournisseurNom,
        Double prixUnitaire,
        Integer quantiteRecommandee) {
            this.fournisseurId = fournisseurId;
            this.fournisseurNom = fournisseurNom;
            this.prixUnitaire = prixUnitaire;
            this.quantiteRecommandee = quantiteRecommandee;
    }

    public Long getFournisseurId() {
        return fournisseurId;
    }

    public void setFournisseurId(Long fournisseurId) {
        this.fournisseurId = fournisseurId;
    }

    public String getFournisseurNom() {
        return fournisseurNom;
    }

    public void setFournisseurNom(String fournisseurNom) {
        this.fournisseurNom = fournisseurNom;
    }

    public Double getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(Double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public Integer getQuantiteRecommandee() {
        return quantiteRecommandee;
    }

    public void setQuantiteRecommandee(Integer quantiteRecommandee) {
        this.quantiteRecommandee = quantiteRecommandee;
    }
}