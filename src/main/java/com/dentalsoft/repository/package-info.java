/**
 * Accès aux données (Spring Data JPA) : une interface {@code JpaRepository}
 * par table de docs/schema-mysql.sql, dans le même ordre que le schéma.
 *
 * <p>Les requêtes dérivées (findByEmail, recherches patients BF-12,
 * plannings BF-18, impayés BF-44...) arrivent avec leur sprint — une
 * méthode vide aujourd'hui plutôt qu'une requête inventée à l'avance.
 */
package com.dentalsoft.repository;
