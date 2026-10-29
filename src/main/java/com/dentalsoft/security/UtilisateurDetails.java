package com.dentalsoft.security;

import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.Utilisateur;
import java.io.Serializable;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Principal de la session : {@link Utilisateur} réduit aux attributs
 * nécessaires à l'authentification (BF-01) et au contrôle de rôle (BNF-S2).
 *
 * <p>Le hash n'est jamais exposé hors de cette classe ni journalisé
 * (BNF-S8 : pas de secrets dans les logs).
 */
public class UtilisateurDetails implements UserDetails, Serializable {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String nom;
    private final String prenom;
    private final String email;
    private final String motDePasseHash;
    private final Role role;
    private final boolean actif;

    public UtilisateurDetails(Utilisateur u) {
        this.id = u.getId();
        this.nom = u.getNom();
        this.prenom = u.getPrenom();
        this.email = u.getEmail();
        this.motDePasseHash = u.getMotDePasseHash();
        this.role = u.getRole();
        this.actif = u.isActif();
    }

    @Override
    public List<SimpleGrantedAuthority> getAuthorities() {
        // Un seul rôle unique par compte (BF-04).
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return motDePasseHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        // BF-05 : le compte désactivé ne peut plus s'authentifier.
        return actif;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActif() {
        return actif;
    }

    /** Initiales pour l'avatar du gabarit (ex. « ML »). */
    public String getInitiales() {
        String init = (prenom == null || prenom.isEmpty()) ? "?" : prenom.substring(0, 1);
        init += (nom == null || nom.isEmpty()) ? "?" : nom.substring(0, 1);
        return init.toUpperCase();
    }

    /** Libellé français du rôle pour l'interface. */
    public String getRoleLibelle() {
        return role.getLibelle();
    }
}
