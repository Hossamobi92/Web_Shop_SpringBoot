package com.projekt.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Eingabedaten zum Anlegen oder Ändern eines Produkts.
 */
public record ProductRequest(
        @NotBlank(message = "Name darf nicht leer sein.")
        @Size(min = 2, max = 100, message = "Name muss 2 bis 100 Zeichen lang sein.")
        String name,

        @Size(max = 255, message = "Beschreibung darf höchstens 255 Zeichen lang sein.")
        String description,

        @NotNull(message = "Preis ist erforderlich.")
        @Positive(message = "Preis muss positiv sein.")
        @Digits(integer = 8, fraction = 2, message = "Preis darf höchstens 2 Nachkommastellen haben.")
        BigDecimal price
) {
}
