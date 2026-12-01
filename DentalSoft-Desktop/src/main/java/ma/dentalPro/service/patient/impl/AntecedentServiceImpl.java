package ma.dentalPro.service.patient.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import ma.dentalPro.domain.enums.TypeAntecedent;
import ma.dentalPro.domain.patient.Antecedent;
import ma.dentalPro.dto.patient.mapper.PatientDtoMapper;
import ma.dentalPro.dto.patient.response.AntecedentDto;
import ma.dentalPro.repository.api.patient.AntecedentRepo;
import ma.dentalPro.service.patient.api.AntecedentService;
import ma.dentalPro.service.shared.exception.ServiceException;

@AllArgsConstructor
public class AntecedentServiceImpl implements AntecedentService {

    private final AntecedentRepo antecedentRepo;

    @Override public List<AntecedentDto> findAll() {
        return antecedentRepo.findAll().stream().map(PatientDtoMapper::toAntecedent).toList();
    }

    @Override public List<AntecedentDto> findAvailable() {
        return antecedentRepo.findActifs().stream().map(PatientDtoMapper::toAntecedent).toList();
    }

    @Override public List<AntecedentDto> findByType(TypeAntecedent type) {
        if (type == null) throw new ServiceException("Le type d'antécédent est obligatoire");
        return antecedentRepo.findByType(type).stream().map(PatientDtoMapper::toAntecedent).toList();
    }

    @Override public AntecedentDto save(AntecedentDto dto) {
        if (dto == null) throw new ServiceException("L'antécédent est obligatoire");
        var antecedent = PatientDtoMapper.toAntecedent(dto);
        antecedent.setIdAntecedent(null);
        return PatientDtoMapper.toAntecedent(antecedentRepo.save(antecedent));
    }

    @Override public boolean update(AntecedentDto dto) {
        if (dto == null || dto.id() == null) {
            throw new ServiceException("L'antécédent et son identifiant sont obligatoires");
        }
        return antecedentRepo.update(PatientDtoMapper.toAntecedent(dto));
    }

    @Override public boolean deleteById(Long id) {
        requireId(id, "L'identifiant de l'antécédent est obligatoire");
        return antecedentRepo.deleteById(id);
    }

    @Override public List<AntecedentDto> findByPatientId(Long patientId) {
        requireId(patientId, "L'identifiant du patient est obligatoire");
        return antecedentRepo.findByPatientId(patientId).stream()
                .map(PatientDtoMapper::toAntecedent).toList();
    }

    @Override public List<Antecedent> resolveActive(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return ids.stream().distinct().map(id -> {
            requireId(id, "Un identifiant d'antécédent est invalide");
            var antecedent = antecedentRepo.findById(id);
            if (antecedent == null || !antecedent.isActif()) {
                throw new ServiceException("Antécédent actif introuvable : " + id);
            }
            return antecedent;
        }).toList();
    }

    @Override public void replaceForPatient(Long patientId, List<Antecedent> antecedents) {
        requireId(patientId, "L'identifiant du patient est obligatoire");
        antecedentRepo.replaceForPatient(patientId, antecedents == null ? List.of() : antecedents);
    }

    private void requireId(Long id, String message) {
        if (id == null || id <= 0) throw new ServiceException(message);
    }
}

