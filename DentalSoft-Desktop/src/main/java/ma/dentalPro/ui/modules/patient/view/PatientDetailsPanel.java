package ma.dentalPro.ui.modules.patient.view;

import java.awt.*;
import javax.swing.*;
import ma.dentalPro.dto.patient.response.PatientDetailsDto;
import ma.dentalPro.ui.view.palette.Theme;

/** Fiche de consultation structurée d'un patient. */
public class PatientDetailsPanel extends JPanel {

    public PatientDetailsPanel(PatientDetailsDto patient, Runnable back, Runnable medicalRecord) {
        this(patient, back, medicalRecord, null);
    }

    public PatientDetailsPanel(PatientDetailsDto patient, Runnable back, Runnable medicalRecord,
                               Runnable edit) {
        setLayout(new BorderLayout(Theme.SPACE_MD, Theme.SPACE_MD));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(Theme.SPACE_LG, Theme.SPACE_LG, Theme.SPACE_LG, Theme.SPACE_LG));

        var header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        var title = new JLabel("Profil de " + patient.nomComplet(),
                Theme.symbol(Theme.Symbol.DETAILS, 28, Theme.ACCENT), JLabel.LEFT);
        title.setFont(Theme.titleFont());
        var backButton = Theme.actionButton("Retour aux patients", Theme.Symbol.BACK, false);
        backButton.addActionListener(event -> back.run());
        header.add(backButton, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        if (edit != null) {
            var editButton = Theme.actionButton("Modifier ce profil", Theme.Symbol.EDIT, false);
            editButton.addActionListener(event -> edit.run()); header.add(editButton, BorderLayout.EAST);
        }
        add(header, BorderLayout.NORTH);

        var content = new JPanel(new GridLayout(0, 2, Theme.SPACE_MD, Theme.SPACE_SM));
        content.setBackground(Theme.SURFACE);
        content.setBorder(Theme.cardBorder());
        addField(content, "CIN", patient.cin(), Theme.Symbol.ID_CARD);
        addField(content, "Date de naissance", Theme.formatDate(patient.dateNaissance()), Theme.Symbol.CALENDAR);
        addField(content, "Sexe", patient.sexe(), Theme.Symbol.SEX);
        addField(content, "Téléphone", patient.telephone(), Theme.Symbol.PHONE);
        addField(content, "Email", patient.email(), Theme.Symbol.EMAIL);
        addField(content, "Adresse", patient.adresse(), Theme.Symbol.ADDRESS);
        addField(content, "Profession", patient.profession(), Theme.Symbol.WORK);
        addField(content, "Groupe sanguin", patient.groupeSanguin(), Theme.Symbol.BLOOD);
        addField(content, "Mutuelle", patient.mutuelle(), Theme.Symbol.INSURANCE);
        addField(content, "N° assurance", patient.numeroAssurance(), Theme.Symbol.INSURANCE);
        addField(content, "Contact d'urgence", patient.contactUrgenceNom(), Theme.Symbol.EMERGENCY);
        addField(content, "Tél. urgence", patient.contactUrgenceTelephone(), Theme.Symbol.PHONE);
        addField(content, "Antécédents", patient.antecedents().isEmpty()
                ? "Aucun" : patient.antecedents().stream().map(a -> a.libelle())
                .reduce((a, b) -> a + ", " + b).orElse(""), Theme.Symbol.ANTECEDENT);
        var profile = new JPanel(new BorderLayout(Theme.SPACE_LG, 0)); profile.setOpaque(false);
        var avatar = new JLabel(Theme.avatar(ma.dentalPro.domain.enums.RoleType.SECRETAIRE,
                patient.sexe(), 180), JLabel.CENTER);
        avatar.setPreferredSize(new java.awt.Dimension(220, 0));
        profile.add(avatar, BorderLayout.WEST); profile.add(content, BorderLayout.CENTER);
        add(profile, BorderLayout.CENTER);

        var dossier = Theme.actionButton("Ouvrir le dossier médical", Theme.Symbol.DOSSIER, true);
        dossier.addActionListener(event -> medicalRecord.run());
        add(dossier, BorderLayout.SOUTH);
    }

    private void addField(JPanel panel, String label, Object value, Theme.Symbol symbol) {
        var key = new JLabel(label, Theme.symbol(symbol, 15, Theme.PRIMARY), JLabel.LEFT);
        key.setFont(Theme.font(java.awt.Font.BOLD, 14));
        key.setForeground(Theme.TEXT_MUTED);
        panel.add(key);
        panel.add(new JLabel(value == null ? "Non renseigné" : value.toString()));
    }
}
