package ma.dentalPro.dto.patient.request;

import java.time.LocalDate;
import java.util.List;
import ma.dentalPro.domain.enums.GroupeSanguin;
import ma.dentalPro.domain.enums.Sexe;

/** Données nécessaires à l'enregistrement d'un patient. */
public record PatientCreateRequest(
        String nom,
        String prenom,
        Integer age,
        LocalDate dateNaissance,
        Sexe sexe,
        String cin,
        String telephone,
        String email,
        String adresse,
        String profession,
        GroupeSanguin groupeSanguin,
        String mutuelle,
        String numeroAssurance,
        String contactUrgenceNom,
        String contactUrgenceTelephone,
        Long medecinCreateurId,
        List<Long> antecedentIds
) { }
