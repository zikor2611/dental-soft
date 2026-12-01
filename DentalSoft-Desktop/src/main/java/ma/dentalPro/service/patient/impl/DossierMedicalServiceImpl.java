package ma.dentalPro.service.patient.impl;

import lombok.AllArgsConstructor;
import ma.dentalPro.domain.patient.DossierMedical;
import ma.dentalPro.domain.patient.Patient;
import ma.dentalPro.domain.users.Medecin;
import ma.dentalPro.dto.patient.mapper.PatientDtoMapper;
import ma.dentalPro.dto.patient.request.DossierMedicalUpdateRequest;
import ma.dentalPro.dto.patient.response.DossierMedicalDto;
import ma.dentalPro.repository.api.patient.DossierMedicalRepo;
import ma.dentalPro.service.patient.api.DossierMedicalService;
import ma.dentalPro.service.shared.exception.ServiceException;

@AllArgsConstructor
public class DossierMedicalServiceImpl implements DossierMedicalService {

    private final DossierMedicalRepo dossierRepo;

    @Override public DossierMedicalDto findByPatientId(Long patientId) {
        requireId(patientId, "L'identifiant du patient est obligatoire");
        return PatientDtoMapper.toDossier(dossierRepo.findByPatientId(patientId));
    }

    @Override public DossierMedical createInitialDossier(Patient patient, Long medecinId) {
        if (patient == null || patient.getIdPatient() == null) {
            throw new ServiceException("Le patient enregistré est obligatoire");
        }
        patient.initialiserDossierMedical(medecinReference(medecinId));
        var dossier = patient.getDossierMedical();
        dossier.setPatientProprietaire(patient);
        dossier.setMedecinCreateur(medecinReference(medecinId));
        return dossierRepo.save(dossier);
    }

    @Override public boolean update(DossierMedicalUpdateRequest request) {
        if (request == null || request.idDossier() == null) {
            throw new ServiceException("Le dossier médical et son identifiant sont obligatoires");
        }
        var dossier = dossierRepo.findById(request.idDossier());
        if (dossier == null) throw new ServiceException("Dossier médical introuvable");
        if (request.numeroDossier() == null || request.numeroDossier().isBlank()) {
            throw new ServiceException("Le numéro du dossier est obligatoire");
        }
        dossier.setNumeroDossier(request.numeroDossier().trim());
        dossier.setMedecinCreateur(medecinReference(request.medecinCreateurId()));
        return dossierRepo.update(dossier);
    }

    private Medecin medecinReference(Long id) {
        if (id == null) return null;
        requireId(id, "L'identifiant du médecin est invalide");
        var medecin = new Medecin();
        medecin.setId(id);
        return medecin;
    }

    private void requireId(Long id, String message) {
        if (id == null || id <= 0) throw new ServiceException(message);
    }
}
