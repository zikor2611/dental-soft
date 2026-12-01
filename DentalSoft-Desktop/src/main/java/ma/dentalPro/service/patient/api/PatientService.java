package ma.dentalPro.service.patient.api;

import java.util.List;
import ma.dentalPro.dto.patient.request.PatientGroupField;
import ma.dentalPro.dto.patient.request.PatientSortField;
import ma.dentalPro.dto.patient.request.PatientUpdateRequest;
import ma.dentalPro.dto.patient.request.SortDirection;
import ma.dentalPro.dto.patient.response.PatientDetailsDto;
import ma.dentalPro.dto.patient.response.PatientPageDto;
import ma.dentalPro.dto.patient.response.PatientSummaryDto;

/** Cas d'utilisation du module patient. */
public interface PatientService {

    List<PatientSummaryDto> findAll();

    List<PatientSummaryDto> getPatientsSortedByName();

    PatientDetailsDto findById(Long idPatient);

    PatientDetailsDto update(PatientUpdateRequest request);

    boolean deleteById(Long idPatient);

    List<PatientSummaryDto> findByNomLike(String nom);

    PatientPageDto findPage(int page, int pageSize, String recherche);

    PatientPageDto findPage(int page, int pageSize, String recherche,
                            PatientSortField sortField, SortDirection direction,
                            PatientGroupField groupField);

}
