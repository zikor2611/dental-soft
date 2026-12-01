package ma.dentalPro.repository.mySql.patient;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import ma.dentalPro.domain.patient.Patient;
import ma.dentalPro.repository.api.patient.AntecedentRepo;
import ma.dentalPro.repository.api.patient.DossierMedicalRepo;
import ma.dentalPro.repository.api.patient.PatientRepo;
import ma.dentalPro.repository.jdbc.JdbcUtil;
import ma.dentalPro.repository.jdbc.RowMappers;
import ma.dentalPro.shared.RepositoryException;

/**
 * Repository JDBC/MySQL de la table patients. Le chargement enrichit l'entité
 * avec ses relations, mais leur écriture est orchestrée par la couche service.
 */
public class PatientRepoImpl implements PatientRepo {

    private static final String SELECT_COLUMNS = """
            id_patient, nom, prenom, age, date_naissance, sexe, cin,
            telephone, email, adresse, profession, groupe_sanguin,
            mutuelle, numero_assurance, contact_urgence_nom,
            contact_urgence_telephone
            """;

    private final Connection connection;
    private final AntecedentRepo antecedentRepo;
    private final DossierMedicalRepo dossierMedicalRepo;

    public PatientRepoImpl(Connection connection) {
        this.connection = connection;
        antecedentRepo = new AntecedentRepoImpl(connection);
        dossierMedicalRepo = new DossierMedicalRepoImpl(connection);
    }

    @Override
    public List<Patient> findAll() {
        return findPatients("SELECT " + SELECT_COLUMNS + " FROM patients ORDER BY id_patient");
    }

    @Override
    public Patient findById(Long identity) {
        if (identity == null) return null;
        var patients = findPatients(
                "SELECT " + SELECT_COLUMNS + " FROM patients WHERE id_patient = ?", identity);
        return patients.isEmpty() ? null : patients.getFirst();
    }

    @Override
    public List<Patient> findByNomLike(String mc) {
        var motif = "%" + (mc == null ? "" : mc.trim()) + "%";
        return findPatients("SELECT " + SELECT_COLUMNS + """
                 FROM patients
                 WHERE LOWER(nom) LIKE LOWER(?) OR LOWER(prenom) LIKE LOWER(?)
                 ORDER BY nom, prenom
                """, motif, motif);
    }

    @Override
    public Patient save(Patient patient) {
        requirePatient(patient);
        var sql = """
                INSERT INTO patients (
                    nom, prenom, age, date_naissance, sexe, cin, telephone,
                    email, adresse, profession, groupe_sanguin, mutuelle,
                    numero_assurance, contact_urgence_nom, contact_urgence_telephone
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        PreparedStatement statement = null;
        ResultSet generatedKeys = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, true, patientParameters(patient));
            var affectedRows = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Ajout du patient", affectedRows);
            if (affectedRows == 0) throw new RepositoryException("Aucun patient n'a été ajouté");

            generatedKeys = statement.getGeneratedKeys();
            if (!generatedKeys.next()) {
                throw new RepositoryException("MySQL n'a retourné aucun identifiant patient");
            }
            patient.setIdPatient(generatedKeys.getLong(1));
            return patient;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant l'enregistrement du patient", e);
        } finally {
            JdbcUtil.closeResource(generatedKeys);
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public boolean update(Patient patient) {
        if (patient == null || patient.getIdPatient() == null) return false;
        requirePatient(patient);
        var sql = """
                UPDATE patients SET
                    nom = ?, prenom = ?, age = ?, date_naissance = ?, sexe = ?,
                    cin = ?, telephone = ?, email = ?, adresse = ?, profession = ?,
                    groupe_sanguin = ?, mutuelle = ?, numero_assurance = ?,
                    contact_urgence_nom = ?, contact_urgence_telephone = ?
                WHERE id_patient = ?
                """;
        PreparedStatement statement = null;
        try {
            var parameters = new ArrayList<>(Arrays.asList(patientParameters(patient)));
            parameters.add(patient.getIdPatient());
            statement = JdbcUtil.prepareStatement(connection, sql, false, parameters.toArray());
            var affectedRows = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Modification du patient", affectedRows);
            if (affectedRows == 0 && !patientExists(patient.getIdPatient())) {
                return false;
            }
            return true;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException(
                    "Erreur pendant la modification du patient " + patient.getIdPatient(), e);
        } finally {
            JdbcUtil.closeResource(statement);
        }
    }

    @Override
    public boolean delete(Patient patient) {
        return patient != null && deleteById(patient.getIdPatient());
    }

    @Override
    public boolean deleteById(Long identity) {
        if (identity == null) return false;
        PreparedStatement statement = null;
        try {
            statement = JdbcUtil.prepareStatement(
                    connection, "DELETE FROM patients WHERE id_patient = ?", false, identity);
            var affectedRows = statement.executeUpdate();
            JdbcUtil.logAffectedRows("Suppression du patient", affectedRows);
            return affectedRows > 0;
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la suppression du patient " + identity, e);
        } finally {
            JdbcUtil.closeResource(statement);
        }
    }

    private List<Patient> findPatients(String sql, Object... parameters) {
        var patients = new ArrayList<Patient>();
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = JdbcUtil.prepareStatement(connection, sql, false, parameters);
            resultSet = statement.executeQuery();
            while (resultSet.next()) patients.add(RowMappers.toPatient(resultSet));
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException("Erreur pendant la lecture des patients", e);
        } finally {
            JdbcUtil.closeResource(resultSet);
            JdbcUtil.closeResource(statement);
        }
        patients.forEach(this::chargerRelations);
        return patients;
    }

    private void chargerRelations(Patient patient) {
        patient.chargerAntecedents(antecedentRepo.findByPatientId(patient.getIdPatient()));
        patient.setDossierMedical(dossierMedicalRepo.findByPatient(patient));
    }

    private Object[] patientParameters(Patient patient) {
        return new Object[] {
                patient.getNom(), patient.getPrenom(), patient.getAge(),
                patient.getDateNaissance() == null ? null : Date.valueOf(patient.getDateNaissance()),
                patient.getSexe() == null ? null : patient.getSexe().name(),
                patient.getCin(), patient.getTelephone(), patient.getEmail(), patient.getAdresse(),
                patient.getProfession(),
                patient.getGroupeSanguin() == null ? null : patient.getGroupeSanguin().name(),
                patient.getMutuelle(), patient.getNumeroAssurance(),
                patient.getContactUrgenceNom(), patient.getContactUrgenceTelephone()
        };
    }

    private void requirePatient(Patient patient) {
        if (patient == null) throw new IllegalArgumentException("Le patient est obligatoire");
        if (patient.getNom() == null || patient.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom du patient est obligatoire");
        }
    }

    private boolean patientExists(Long patientId) {
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            statement = JdbcUtil.prepareStatement(
                    connection, "SELECT 1 FROM patients WHERE id_patient = ?", false, patientId);
            resultSet = statement.executeQuery();
            return resultSet.next();
        } catch (SQLException e) {
            throw JdbcUtil.dataAccessException(
                    "Erreur pendant la vérification du patient " + patientId, e);
        } finally {
            JdbcUtil.closeResource(resultSet);
            JdbcUtil.closeResource(statement);
        }
    }

}
