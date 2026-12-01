package com.dentalsoft.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * RG5 : montants décimaux, jamais de virgule flottante. Vérifie le format
 * d'affichage français et la lecture tolérante des deux séparateurs.
 */
class MontantsTest {

    @Test
    @DisplayName("Affichage : virgule française et deux décimales")
    void formateAvecVirgule() {
        assertEquals("85,00 €", Montants.format(new BigDecimal("85")));
        assertEquals("85,50 €", Montants.format(new BigDecimal("85.5")));
        assertEquals("1240,00 €", Montants.format(new BigDecimal("1240")));
        assertEquals("—", Montants.format(null));
    }

    @Test
    @DisplayName("Champ de saisie : sans symbole monétaire")
    void formateChampSansSymbole() {
        assertEquals("85,00", Montants.champ(new BigDecimal("85")));
        assertEquals("", Montants.champ(null));
    }

    @Test
    @DisplayName("Lecture : « 85 », « 85,00 », « 85.00 », « 1 234,56 € »")
    void litLesDeuxSeparateurs() {
        assertEquals(new BigDecimal("85.00"), Montants.parse("85"));
        assertEquals(new BigDecimal("85.00"), Montants.parse("85,00"));
        assertEquals(new BigDecimal("85.00"), Montants.parse("85.00"));
        assertEquals(new BigDecimal("1234.56"), Montants.parse("1 234,56"));
        assertEquals(new BigDecimal("1234.56"), Montants.parse("1 234,56 €"));
        assertEquals(new BigDecimal("1234.56"), Montants.parse("1.234,56"));
    }

    @Test
    @DisplayName("Arrondi commercial au centime")
    void arronditAuCentime() {
        assertEquals(new BigDecimal("85.01"), Montants.parse("85,005"));
    }

    @Test
    @DisplayName("Saisie vide ou invalide : refus explicite")
    void refuseSaisieInvalide() {
        assertThrows(IllegalArgumentException.class, () -> Montants.parse(null));
        assertThrows(IllegalArgumentException.class, () -> Montants.parse("   "));
        assertThrows(IllegalArgumentException.class, () -> Montants.parse("abc"));
        assertThrows(IllegalArgumentException.class, () -> Montants.parse("12,34,56"));
    }
}
