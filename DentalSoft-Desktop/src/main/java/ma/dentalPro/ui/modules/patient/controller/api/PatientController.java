package ma.dentalPro.ui.modules.patient.controller.api;

import java.util.List;
import ma.dentalPro.dto.patient.request.*;
import ma.dentalPro.dto.patient.response.*;
import ma.dentalPro.dto.security.authentication.UserPrincipal;

/**
 * Contrat des opérations exposées par un contrôleur de patients.
 */
public interface PatientController {

    void getAllPatients();

    void showPatients(UserPrincipal principal);

    PatientPageDto loadPage(int page, String recherche);

    PatientPageDto loadPage(int page, String recherche, PatientSortField sortField,
                            SortDirection direction, PatientGroupField groupField);

    PatientDetailsDto findById(Long idPatient);

    PatientDetailsDto save(PatientCreateRequest request);

    PatientDetailsDto update(PatientUpdateRequest request);

    boolean delete(Long idPatient);

    List<PatientSummaryDto> findByNomLike(String nom);

    List<AntecedentDto> getAntecedentsDisponibles();

    List<AntecedentDto> getAllAntecedents();

    AntecedentDto saveAntecedent(AntecedentDto antecedent);

    boolean updateAntecedent(AntecedentDto antecedent);

    boolean deleteAntecedent(Long idAntecedent);

    DossierMedicalDto getDossierMedical(Long idPatient);

    boolean updateDossierMedical(DossierMedicalUpdateRequest request);
}
