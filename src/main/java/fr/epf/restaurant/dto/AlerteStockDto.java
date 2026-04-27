package fr.epf.restaurant.dto;

public class AlerteStockDto {
    private String nomIngredient;
    private Integer stockActuel;
    private Integer seuilCritique;
    private Integer quantiteACommander;

    public AlerteStockDto(String nomIngredient,
                            Integer stockActuel,
                            Integer seuilCritique,
                            Integer quantiteACommander) {
        this.nomIngredient = nomIngredient;
        this.stockActuel = stockActuel;
        this.seuilCritique = seuilCritique;
        this.quantiteACommander = quantiteACommander;
    }

    public String getNomIngredient() {
        return nomIngredient;
    }

    public void setNomIngredient(String nomIngredient) {
        this.nomIngredient = nomIngredient;
    }

    public Integer getStockActuel() {
        return stockActuel;
    }

    public void setStockActuel(Integer stockActuel) {
        this.stockActuel = stockActuel;
    }

    public Integer getSeuilCritique() {
        return seuilCritique;
    }

    public void setSeuilCritique(Integer seuilCritique) {
        this.seuilCritique = seuilCritique;
    }

    public Integer getQuantiteACommander() {
        return quantiteACommander;
    }

    public void setQuantiteACommander(Integer quantiteACommander) {
        this.quantiteACommander = quantiteACommander;
    }
}
