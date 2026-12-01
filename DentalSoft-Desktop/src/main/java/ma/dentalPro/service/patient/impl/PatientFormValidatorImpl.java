package ma.dentalPro.service.patient.impl;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import ma.dentalPro.dto.patient.request.PatientCreateRequest;
import ma.dentalPro.dto.patient.request.PatientUpdateRequest;
import ma.dentalPro.service.patient.api.PatientFormValidator;

/** Validation sans dépendance Swing, réutilisable par toute interface. */
public class PatientFormValidatorImpl implements PatientFormValidator {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Override
    public Map<String, String> validate(PatientCreateRequest request) {
        if (request == null) return Map.of("_global", "Le formulaire est obligatoire");
        return validateFields(request.nom(), request.age(), request.email(), request.telephone());
    }

    @Override
    public Map<String, String> validate(PatientUpdateRequest request) {
        if (request == null) return Map.of("_global", "Le formulaire est obligatoire");
        var errors = validateFields(request.nom(), request.age(), request.email(), request.telephone());
        if (request.idPatient() == null || request.idPatient() <= 0) {
            errors.put("idPatient", "Patient invalide");
        }
        return errors;
    }

    private Map<String, String> validateFields(
            String nom,
            Integer age,
            String email,
            String telephone
    ) {
        var errors = new LinkedHashMap<String, String>();
        if (nom == null || nom.isBlank()) errors.put("nom", "Le nom est obligatoire");
        if (age != null && (age < 0 || age > 130)) errors.put("age", "L'âge doit être entre 0 et 130");
        if (email != null && !email.isBlank() && !EMAIL.matcher(email.trim()).matches()) {
            errors.put("email", "Adresse email invalide");
        }
        if (telephone != null && !telephone.isBlank()
                && !telephone.replaceAll("[ +()-]", "").matches("\\d{8,15}")) {
            errors.put("telephone", "Numéro de téléphone invalide");
        }
        return errors;
    }
}
