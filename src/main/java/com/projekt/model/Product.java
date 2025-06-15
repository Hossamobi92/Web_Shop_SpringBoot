package com.projekt.model;


import jakarta.persistence.*; // Verbindung zur Datenbank

@Entity
@Table(name = "products")

public class Product {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // eindeutige ID von Spring wird automatisch erzeugt
    private long id;

    @Column(nullable = false)
    private String name;
    private String description;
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


