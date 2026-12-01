package ma.dentalPro.dto.patient.mapper;

import java.util.Collection;
import ma.dentalPro.domain.enums.GroupeSanguin;
import ma.dentalPro.domain.patient.Antecedent;
import ma.dentalPro.domain.patient.DossierMedical;
import ma.dentalPro.domain.patient.Patient;
import ma.dentalPro.domain.users.Medecin;
import ma.dentalPro.dto.patient.request.PatientCreateRequest;
import ma.dentalPro.dto.patient.request.PatientUpdateRequest;
import ma.dentalPro.dto.patient.response.AntecedentDto;
import ma.dentalPro.dto.patient.response.DossierMedicalDto;
import ma.dentalPro.dto.patient.response.PatientDetailsDto;
import ma.dentalPro.dto.patient.response.PatientSummaryDto;

/** Convertit les entités du module patient en DTO et inversement. */
public final class PatientDtoMapper {

    private PatientDtoMapper() { }

    public static Patient toPatient(
            PatientCreateRequest request,
            Collection<Antecedent> antecedents,
            Medecin medecinCreateur
    ) {
        var patient = new Patient();
        applyCommonFields(patient, request.nom(), request.prenom(), request.age(),
                request.dateNaissance(), request.sexe(), request.cin(), request.telephone(),
                request.email(), request.adresse(), request.profession(), request.groupeSanguin(),
                request.mutuelle(), request.numeroAssurance(), request.contactUrgenceNom(),
                request.contactUrgenceTelephone());
        patient.chargerAntecedents(antecedents);
        patient.initialiserDossierMedical(medecinCreateur);
        return patient;
    }

    public static void apply(
            PatientUpdateRequest request,
            Patient patient,
            Collection<Antecedent> antecedents
    ) {
        applyCommonFields(patient, request.nom(), request.prenom(), request.age(),
                request.dateNaissance(), request.sexe(), request.cin(), request.telephone(),
                request.email(), request.adresse(), request.profession(), request.groupeSanguin(),
                request.mutuelle(), request.numeroAssurance(), request.contactUrgenceNom(),
                request.contactUrgenceTelephone());
        patient.chargerAntecedents(antecedents);
    }

    public static PatientSummaryDto toSummary(Patient patient) {
        var dossier = patient.getDossierMedical();
        return new PatientSummaryDto(
                patient.getIdPatient(), patient.getNomComplet(), patient.getAge(),
                patient.getTelephone(), patient.getEmail(),
                dossier == null ? null : dossier.getNumeroDossier(), patient.getSexe(),
                extractCity(patient.getAdresse()));
    }

    private static String extractCity(String address) {
        if (address == null || address.isBlank()) return "Non renseignée";
        var parts = address.split(",");
        return parts[parts.length - 1].trim();
    }

    public static PatientDetailsDto toDetails(Patient patient) {
        return new PatientDetailsDto(
                patient.getIdPatient(), patient.getNom(), patient.getPrenom(),
                patient.getNomComplet(), patient.getAge(), patient.getDateNaissance(),
                patient.getSexe(), patient.getCin(), patient.getTelephone(), patient.getEmail(),
                patient.getAdresse(), patient.getProfession(), patient.getGroupeSanguin(),
                patient.getMutuelle(), patient.getNumeroAssurance(),
                patient.getContactUrgenceNom(), patient.getContactUrgenceTelephone(),
                toDossier(patient.getDossierMedical()),
                patient.getAntecedents().stream().map(PatientDtoMapper::toAntecedent).toList());
    }

    public static AntecedentDto toAntecedent(Antecedent antecedent) {
        return new AntecedentDto(
                antecedent.getIdAntecedent(), antecedent.getCode(), antecedent.getType(),
                antecedent.getLibelle(), antecedent.getDescription(), antecedent.getPriorite(),
                antecedent.isActif());
    }

    public static Antecedent toAntecedent(AntecedentDto dto) {
        return Antecedent.builder()
                .idAntecedent(dto.id())
                .code(dto.code())
                .type(dto.type())
                .libelle(dto.libelle())
                .description(dto.description())
                .priorite(dto.priorite())
                .actif(dto.actif())
                .build();
    }

    public static DossierMedicalDto toDossier(DossierMedical dossier) {
        if (dossier == null) return null;
        return new DossierMedicalDto(
                dossier.getIdDossier(), dossier.getNumeroDossier(),
                dossier.getPatientProprietaire() == null
                        ? null : dossier.getPatientProprietaire().getIdPatient(),
                dossier.getMedecinCreateur() == null ? null : dossier.getMedecinCreateur().getId(),
                dossier.getDateCreation(), dossier.getDateDerniereMiseAJour());
    }

    private static void applyCommonFields(
            Patient patient,
            String nom,
            String prenom,
            Integer age,
            java.time.LocalDate dateNaissance,
            ma.dentalPro.domain.enums.Sexe sexe,
            String cin,
            String telephone,
            String email,
            String adresse,
            String profession,
            GroupeSanguin groupeSanguin,
            String mutuelle,
            String numeroAssurance,
            String contactUrgenceNom,
            String contactUrgenceTelephone
    ) {
        patient.setNom(nom);
        patient.setPrenom(prenom);
        patient.setAge(age);
        patient.setDateNaissance(dateNaissance);
        patient.setSexe(sexe);
        patient.setCin(cin);
        patient.setTelephone(telephone);
        patient.setEmail(email);
        patient.setAdresse(adresse);
        patient.setProfession(profession);
        patient.setGroupeSanguin(groupeSanguin == null ? GroupeSanguin.INCONNU : groupeSanguin);
        patient.setMutuelle(mutuelle);
        patient.setNumeroAssurance(numeroAssurance);
        patient.setContactUrgenceNom(contactUrgenceNom);
        patient.setContactUrgenceTelephone(contactUrgenceTelephone);
    }
}
