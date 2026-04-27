package fr.epf.restaurant.model;

import com.fasterxml.jackson.annotation.JsonInclude;

public class Plat {
    private Long id;
    private String nom;
    private String description;
    private Double prix;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private java.util.List<java.util.Map<String, Object>> ingredients;

    public Plat() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Double getPrix() {
        return prix;
    }

    public void setPrix(Double prix) {
        this.prix = prix;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public java.util.List<java.util.Map<String, Object>> getIngredients() {
        return ingredients;
    }

    public void setIngredients(java.util.List<java.util.Map<String, Object>> ingredients) {
        this.ingredients = ingredients;
    }
}