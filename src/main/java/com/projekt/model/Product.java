package com.projekt.model;

import jakarta.persistence.*; // Verbindung zur Datenbank
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "products")

public class Product {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // eindeutige ID von Spring wird automatisch erzeugt
    private long id;

    @NotBlank(message = "Name darf nicht leer sein ")
    @Size(min=2,max = 100,message = "Name muss zwischen 2 und 100 Zeichen lang sein ")
    @Column(nullable = false)
    private String name;

    @Size(max=255,message = "Darf maximal 255 Zeichen lang sein ")
    private String description;


    @Positive(message = "Preis muss Positive sein ")
    private double price;

    public Product(){}

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}


