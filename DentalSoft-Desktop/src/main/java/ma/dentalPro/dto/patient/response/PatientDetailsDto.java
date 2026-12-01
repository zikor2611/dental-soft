package ma.dentalPro.dto.patient.response;

import java.time.LocalDate;
import java.util.List;
import ma.dentalPro.domain.enums.GroupeSanguin;
import ma.dentalPro.domain.enums.Sexe;

/** Vue complète et structurée de la fiche d'un patient. */
public record PatientDetailsDto(
        Long id,
        String nom,
        String prenom,
        String nomComplet,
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
        DossierMedicalDto dossierMedical,
        List<AntecedentDto> antecedents
) { }
