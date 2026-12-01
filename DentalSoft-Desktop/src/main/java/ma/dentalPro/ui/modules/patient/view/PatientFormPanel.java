package ma.dentalPro.ui.modules.patient.view;

import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import ma.dentalPro.config.ApplicationContext;
import ma.dentalPro.domain.enums.GroupeSanguin;
import ma.dentalPro.domain.enums.PrioriteAntecedent;
import ma.dentalPro.domain.enums.Sexe;
import ma.dentalPro.domain.enums.TypeAntecedent;
import ma.dentalPro.dto.patient.request.PatientCreateRequest;
import ma.dentalPro.dto.patient.request.PatientUpdateRequest;
import ma.dentalPro.dto.patient.response.AntecedentDto;
import ma.dentalPro.dto.patient.response.PatientDetailsDto;
import ma.dentalPro.service.patient.api.PatientFormValidator;
import ma.dentalPro.ui.view.palette.Theme;
import ma.dentalPro.ui.view.palette.alert.Alert;
import ma.dentalPro.ui.view.palette.combos.CustomEnumComboBox;
import ma.dentalPro.ui.view.palette.fields.CustomDateField;
import ma.dentalPro.ui.view.palette.fields.CustomTextField;

/** Formulaire patient intégré à la zone centrale du shell principal. */
public final class PatientFormPanel extends JPanel {
    //————————————————————————————————————————  Form  ——————————————————————————————————————————————————
    private final CustomTextField nom               = field("Nom du patient");
    private final CustomTextField prenom            = field("Prénom du patient");
    private final CustomTextField age               = field("Âge en années");
    private final CustomDateField naissance         = birthDateField();
    private final CustomEnumComboBox<Sexe> sexe     = new CustomEnumComboBox<>(Sexe.class, "Sélectionner le sexe");
    private final CustomTextField cin               = field("Numéro de CIN");
    private final CustomTextField telephone         = field("Ex. 0612345678");
    private final CustomTextField email             = field("nom@exemple.ma");
    private final CustomTextField adresse           = field("Adresse complète");
    private final CustomTextField profession        = field("Profession");
    private final CustomEnumComboBox<GroupeSanguin> groupe =
            new CustomEnumComboBox<>(GroupeSanguin.class, "Sélectionner le groupe sanguin");
    private final CustomTextField mutuelle          = field("Nom de la mutuelle");
    private final CustomTextField assurance         = field("Numéro d'assurance");
    private final CustomTextField urgenceNom        = field("Nom du contact");
    private final CustomTextField urgenceTelephone  = field("Téléphone du contact");
    private final CustomTextField antecedentSearch  = field("Filtrer par code, libellé ou type");
    private final CustomEnumComboBox<TypeAntecedent> antecedentTypeFilter =
            new CustomEnumComboBox<>(TypeAntecedent.class, "Tous les types");
    private final CustomEnumComboBox<PrioriteAntecedent> antecedentPriorityFilter =
            new CustomEnumComboBox<>(PrioriteAntecedent.class, "Toutes les priorités");
    //————————————————————————————————————————  Antecedents  ————————————————————————————————————————————
    private final JPanel antecedentList             = new JPanel(new GridLayout(0, 2, Theme.SPACE_SM, Theme.SPACE_XS));
    //———————————————————————————————————————————————————————————————————————————————————————————————————
    private final Map<String, JLabel> errors        = new LinkedHashMap<>();
    private final Map<String, JComponent> fieldsByKey = new LinkedHashMap<>();
    private final Map<Long, JCheckBox> antecedentChecks = new LinkedHashMap<>();
    private final LinkedHashSet<Long> selectedAntecedentIds = new LinkedHashSet<>();
    private final List<AntecedentDto> antecedents = new ArrayList<>();
    private final PatientFormValidator validator;
    private final PatientDetailsDto existing;
    private final Long doctorId;
    private final Consumer<PatientCreateRequest> createAction;
    private final Consumer<PatientUpdateRequest> updateAction;
    private final Function<AntecedentDto, AntecedentDto> antecedentCreator;
    private final Runnable cancelAction;

    private PatientFormPanel(PatientDetailsDto existing, Long doctorId,
                             List<AntecedentDto> availableAntecedents,
                             Consumer<PatientCreateRequest> createAction,
                             Consumer<PatientUpdateRequest> updateAction,
                             Function<AntecedentDto, AntecedentDto> antecedentCreator,
                             Runnable cancelAction) {
        super(new BorderLayout());
        this.existing = existing;
        this.doctorId = doctorId;
        this.createAction = createAction;
        this.updateAction = updateAction;
        this.antecedentCreator = antecedentCreator;
        this.cancelAction = cancelAction;
        this.validator = ApplicationContext.getInstance().getBean(PatientFormValidator.class);
        if (availableAntecedents != null) antecedents.addAll(availableAntecedents);
        setBackground(Theme.BACKGROUND);
        add(buildPageHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildActionsFooter(), BorderLayout.SOUTH);
        if (existing != null) fill(existing);
    }

    public static PatientFormPanel create(Long doctorId, List<AntecedentDto> antecedents,
                                          Consumer<PatientCreateRequest> action,
                                          Function<AntecedentDto, AntecedentDto> antecedentCreator,
                                          Runnable cancelAction) {
        return new PatientFormPanel(null, doctorId, antecedents, action, null,
                antecedentCreator, cancelAction);
    }

    public static PatientFormPanel edit(PatientDetailsDto patient, List<AntecedentDto> antecedents,
                                        Consumer<PatientUpdateRequest> action,
                                        Function<AntecedentDto, AntecedentDto> antecedentCreator,
                                        Runnable cancelAction) {
        return new PatientFormPanel(patient, null, antecedents, null, action,
                antecedentCreator, cancelAction);
    }

    private JPanel buildPageHeader() {
        var header = new JPanel(new BorderLayout(Theme.SPACE_MD, 0));
        header.setBackground(Theme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(8, Theme.SPACE_MD, 8, Theme.SPACE_MD)));
        var text = new JPanel(new GridLayout(0, 1)); text.setOpaque(false);
        var title = new JLabel(existing == null ? "Ajouter un patient" : "Modifier le patient",
                Theme.symbol(existing == null ? Theme.Symbol.ADD : Theme.Symbol.EDIT,
                        25, Theme.ACCENT), JLabel.LEFT);
        title.setFont(Theme.font(java.awt.Font.BOLD, 27)); title.setForeground(Theme.TEXT);
        var subtitle = new JLabel("Informations administratives, contact et antécédents médicaux");
        subtitle.setForeground(Theme.TEXT_MUTED); text.add(title); text.add(subtitle);
        header.add(text, BorderLayout.WEST);
        header.add(new JLabel(Theme.patientFormHeader(235, 78)), BorderLayout.EAST);
        return header;
    }

    private Component buildCenter() {
        var page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(Theme.BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(
                Theme.SPACE_MD, Theme.SPACE_MD, Theme.SPACE_MD, Theme.SPACE_MD));

        var fields = new JPanel(new GridLayout(0, 2, Theme.SPACE_LG, Theme.SPACE_SM));
        fields.setBackground(Theme.SURFACE);
        fields.setBorder(Theme.cardBorder());
        fields.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.setMaximumSize(new Dimension(Integer.MAX_VALUE, 760));
        addField(fields, "nom", "Nom *", Theme.Symbol.PATIENT, nom);
        addField(fields, "prenom", "Prénom", Theme.Symbol.PATIENT, prenom);
        addField(fields, "age", "Âge", Theme.Symbol.CALENDAR, age);
        addField(fields, "dateNaissance", "Date de naissance", Theme.Symbol.CALENDAR, naissance);
        addField(fields, "sexe", "Sexe", Theme.Symbol.SEX, sexe);
        addField(fields, "cin", "CIN", Theme.Symbol.ID_CARD, cin);
        addField(fields, "telephone", "Téléphone", Theme.Symbol.PHONE, telephone);
        addField(fields, "email", "Adresse email", Theme.Symbol.EMAIL, email);
        addField(fields, "adresse", "Adresse", Theme.Symbol.ADDRESS, adresse);
        addField(fields, "profession", "Profession", Theme.Symbol.WORK, profession);
        addField(fields, "groupeSanguin", "Groupe sanguin", Theme.Symbol.BLOOD, groupe);
        addField(fields, "mutuelle", "Mutuelle", Theme.Symbol.INSURANCE, mutuelle);
        addField(fields, "numeroAssurance", "N° assurance", Theme.Symbol.INSURANCE, assurance);
        addField(fields, "contactUrgenceNom", "Contact d'urgence", Theme.Symbol.EMERGENCY, urgenceNom);
        addField(fields, "contactUrgenceTelephone", "Téléphone d'urgence", Theme.Symbol.PHONE,
                urgenceTelephone);
        page.add(fields);
        page.add(javax.swing.Box.createVerticalStrut(Theme.SPACE_MD));
        page.add(buildAntecedentSelector());

        var scroll = new JScrollPane(page);
        scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(20);
        return scroll;
    }

    private JPanel buildAntecedentSelector() {
        var section = new JPanel(new BorderLayout(Theme.SPACE_SM, Theme.SPACE_SM));
        section.setBackground(Theme.SURFACE); section.setBorder(Theme.cardBorder());
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 560));
        section.setPreferredSize(new Dimension(1200, 470));
        var heading = new JPanel(new BorderLayout(Theme.SPACE_SM, 0)); heading.setOpaque(false);
        var title = new JLabel("Antécédents médicaux du patient",
                Theme.symbol(Theme.Symbol.ANTECEDENT, 20, Theme.ACCENT), JLabel.LEFT);
        title.setFont(Theme.font(java.awt.Font.BOLD, 18));
        var add = Theme.actionButton("Nouvel antécédent", Theme.Symbol.ADD, false);
        add.addActionListener(event -> addAntecedent());
        heading.add(title, BorderLayout.WEST); heading.add(add, BorderLayout.EAST);

        var filters = new JPanel(new GridLayout(1, 3, Theme.SPACE_SM, 0));
        filters.setOpaque(false);
        filters.add(antecedentSearch);
        filters.add(antecedentTypeFilter);
        filters.add(antecedentPriorityFilter);
        var top = new JPanel(new BorderLayout(0, Theme.SPACE_SM)); top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(filters, BorderLayout.CENTER);
        top.add(priorityLegend(), BorderLayout.SOUTH);
        section.add(top, BorderLayout.NORTH);
        antecedentList.setBackground(Theme.SURFACE);
        var listScroll = new JScrollPane(antecedentList);
        listScroll.setPreferredSize(new Dimension(1100, 330));
        listScroll.getVerticalScrollBar().setUnitIncrement(18);
        listScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        section.add(listScroll, BorderLayout.CENTER);
        var help = new JLabel("Cochez tous les risques connus. Utilisez le filtre pour une liste longue.");
        help.setForeground(Theme.TEXT_MUTED); section.add(help, BorderLayout.SOUTH);
        antecedentSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { rebuildAntecedents(); }
            @Override public void removeUpdate(DocumentEvent event) { rebuildAntecedents(); }
            @Override public void changedUpdate(DocumentEvent event) { rebuildAntecedents(); }
        });
        antecedentTypeFilter.addActionListener(event -> rebuildAntecedents());
        antecedentPriorityFilter.addActionListener(event -> rebuildAntecedents());
        rebuildAntecedents();
        return section;
    }

    private JPanel buildActionsFooter() {
        var footer = new JPanel(new BorderLayout()); footer.setBackground(Theme.SURFACE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(9, Theme.SPACE_MD, 9, Theme.SPACE_MD)));
        var help = new JLabel("* Champs obligatoires • Les erreurs sont affichées sous les champs");
        help.setForeground(Theme.TEXT_MUTED); footer.add(help, BorderLayout.WEST);
        var buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.SPACE_SM, 0)); buttons.setOpaque(false);
        var cancel = Theme.actionButton("Annuler", Theme.Symbol.CANCEL_ACTION, false);
        var save = Theme.actionButton(existing == null ? "Ajouter le patient" : "Enregistrer",
                existing == null ? Theme.Symbol.ADD : Theme.Symbol.SAVE, true);
        cancel.addActionListener(event -> cancelAction.run()); save.addActionListener(event -> submit());
        buttons.add(cancel); buttons.add(save); footer.add(buttons, BorderLayout.EAST);
        return footer;
    }

    private void addAntecedent() {
        AntecedentFormDialog.show(this, null, candidate -> {
            // Un antécédent créé depuis un formulaire patient doit être actif
            // pour pouvoir être immédiatement associé par le service métier.
            var activeCandidate = new AntecedentDto(candidate.id(), candidate.code(), candidate.type(),
                    candidate.libelle(), candidate.description(), candidate.priorite(), true);
            var saved = antecedentCreator.apply(activeCandidate);
            antecedents.removeIf(item -> item.id().equals(saved.id()));
            antecedents.add(saved);
            antecedentSearch.setText("");
            rebuildAntecedents();
            var check = antecedentChecks.get(saved.id());
            selectedAntecedentIds.add(saved.id());
            if (check != null) check.setSelected(true);
        });
    }

    private void rebuildAntecedents() {
        var query = antecedentSearch.getText().trim().toLowerCase();
        var selectedType = antecedentTypeFilter.getSelectedEnum();
        var selectedPriority = antecedentPriorityFilter.getSelectedEnum();
        antecedentList.removeAll(); antecedentChecks.clear();
        antecedents.stream()
                .filter(item -> query.isBlank()
                        || item.code().toLowerCase().contains(query)
                        || item.libelle().toLowerCase().contains(query)
                        || item.type().name().toLowerCase().contains(query))
                .filter(item -> selectedType == null || item.type() == selectedType)
                .filter(item -> selectedPriority == null || item.priorite() == selectedPriority)
                .forEach(item -> {
                    var check = new JCheckBox(antecedentLabel(item));
                    check.setFont(Theme.font(java.awt.Font.PLAIN, 14));
                    check.setOpaque(true);
                    check.setBackground(Theme.FIELD_BACKGROUND);
                    check.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Theme.BORDER),
                            BorderFactory.createEmptyBorder(10, 12, 10, 12)));
                    check.setSelected(selectedAntecedentIds.contains(item.id()));
                    check.addActionListener(event -> {
                        if (check.isSelected()) selectedAntecedentIds.add(item.id());
                        else selectedAntecedentIds.remove(item.id());
                    });
                    antecedentChecks.put(item.id(), check); antecedentList.add(check);
                });
        antecedentList.revalidate(); antecedentList.repaint();
    }

    private String antecedentLabel(AntecedentDto item) {
        var priority = switch (item.priorite()) {
            case CRITIQUE -> new String[]{"Critique", colorHex(Theme.ERROR)};
            case ELEVEE -> new String[]{"Élevée", colorHex(Theme.WARNING)};
            case MOYENNE -> new String[]{"Moyenne", colorHex(Theme.PRIMARY_HOVER)};
            case FAIBLE -> new String[]{"Faible", colorHex(Theme.SUCCESS)};
        };
        var typeLabel = item.type().name().toLowerCase().replace('_', ' ');
        return "<html><span style='color:" + priority[1] + ";'><b>[" + priority[0]
                + "]</b></span>&nbsp;&nbsp;<b>" + html(item.libelle()) + "</b>"
                + "<br><span style='color:" + colorHex(Theme.TEXT_MUTED) + ";'>"
                + html(typeLabel) + " · " + html(item.code()) + "</span></html>";
    }

    private JPanel priorityLegend() {
        var legend = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
        legend.setOpaque(false);
        var title = new JLabel("Priorités :");
        title.setFont(Theme.font(java.awt.Font.BOLD, 12));
        title.setForeground(Theme.TEXT_MUTED);
        legend.add(title);
        legend.add(priorityChip("Critique", Theme.ERROR));
        legend.add(priorityChip("Élevée", Theme.WARNING));
        legend.add(priorityChip("Moyenne", Theme.PRIMARY_HOVER));
        legend.add(priorityChip("Faible", Theme.SUCCESS));
        return legend;
    }

    private JLabel priorityChip(String text, java.awt.Color color) {
        var label = new JLabel("[" + text + "]");
        label.setFont(Theme.font(java.awt.Font.BOLD, 12));
        label.setForeground(color);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color),
                BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        return label;
    }

    private String colorHex(java.awt.Color color) {
        return "#%02x%02x%02x".formatted(color.getRed(), color.getGreen(), color.getBlue());
    }

    private String html(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void submit() {
        clearErrors();
        try {
            if (existing == null) {
                var request = createRequest(); var validation = validator.validate(request);
                if (!validation.isEmpty()) { showErrors(validation); return; }
                createAction.accept(request);
            } else {
                var request = updateRequest(); var validation = validator.validate(request);
                if (!validation.isEmpty()) { showErrors(validation); return; }
                updateAction.accept(request);
            }
        } catch (IllegalArgumentException exception) {
            var key = exception.getMessage() != null && exception.getMessage().startsWith("La date")
                    ? "dateNaissance" : "age";
            showErrors(Map.of(key, exception.getMessage()));
        } catch (RuntimeException exception) {
            Alert.error(this, exception.getMessage());
        }
    }

    private void addField(JPanel form, String key, String label, Theme.Symbol symbol, Component component) {
        var block = new JPanel(new BorderLayout(0, Theme.SPACE_XS));
        block.setOpaque(false);
        var caption = new JLabel(label, Theme.symbol(symbol, 16, Theme.PRIMARY), JLabel.LEFT);
        caption.setFont(Theme.font(java.awt.Font.BOLD, 14));
        caption.setIconTextGap(Theme.SPACE_XS);
        var error = new JLabel(" ");
        error.setFont(Theme.errorFont());
        error.setForeground(Theme.ERROR);
        errors.put(key, error);
        if (component instanceof JComponent input) fieldsByKey.put(key, input);
        block.add(caption, BorderLayout.NORTH);
        block.add(component, BorderLayout.CENTER);
        block.add(error, BorderLayout.SOUTH);
        form.add(block);
    }

    private PatientCreateRequest createRequest() {
        return new PatientCreateRequest(text(nom), text(prenom), integer(age), naissance.getDate(),
                sexe.getSelectedEnum(), text(cin), text(telephone), text(email), text(adresse),
                text(profession), groupe.getSelectedEnum(), text(mutuelle),
                text(assurance), text(urgenceNom), text(urgenceTelephone), doctorId, selectedAntecedents());
    }

    private PatientUpdateRequest updateRequest() {
        return new PatientUpdateRequest(existing.id(), text(nom), text(prenom), integer(age), naissance.getDate(),
                sexe.getSelectedEnum(), text(cin), text(telephone), text(email), text(adresse),
                text(profession), groupe.getSelectedEnum(), text(mutuelle), text(assurance),
                text(urgenceNom), text(urgenceTelephone), selectedAntecedents());
    }

    private void showErrors(Map<String, String> validation) {
        validation.forEach((key, message) -> { var label = errors.get(key); if (label != null) label.setText(message); });
        Theme.showFieldError(nom, validation.containsKey("nom"));
        Theme.showFieldError(age, validation.containsKey("age"));
        Theme.showFieldError(email, validation.containsKey("email"));
        Theme.showFieldError(telephone, validation.containsKey("telephone"));
        Theme.showFieldError(naissance, validation.containsKey("dateNaissance"));
        var firstInvalidField = validation.keySet().stream()
                .map(fieldsByKey::get)
                .filter(Objects::nonNull)
                .findFirst();
        firstInvalidField.ifPresent(field -> SwingUtilities.invokeLater(() -> {
            field.scrollRectToVisible(field.getVisibleRect());
            field.requestFocusInWindow();
        }));
        Alert.warning(this, "Le formulaire contient " + validation.size()
                + " erreur(s). Corrigez les champs indiqués.");
    }
    private void clearErrors() {
        errors.values().forEach(label -> label.setText(" "));
        Theme.showFieldError(nom, false); Theme.showFieldError(age, false);
        Theme.showFieldError(email, false); Theme.showFieldError(telephone, false);
        Theme.showFieldError(naissance, false);
    }
    private void fill(PatientDetailsDto patient) {
        set(nom, patient.nom()); set(prenom, patient.prenom()); set(age, patient.age());
        naissance.setDate(patient.dateNaissance()); sexe.setSelectedEnum(patient.sexe()); set(cin, patient.cin());
        set(telephone, patient.telephone()); set(email, patient.email()); set(adresse, patient.adresse());
        set(profession, patient.profession()); groupe.setSelectedEnum(patient.groupeSanguin());
        set(mutuelle, patient.mutuelle()); set(assurance, patient.numeroAssurance());
        set(urgenceNom, patient.contactUrgenceNom()); set(urgenceTelephone, patient.contactUrgenceTelephone());
        patient.antecedents().forEach(item -> {
            selectedAntecedentIds.add(item.id());
            var check = antecedentChecks.get(item.id()); if (check != null) check.setSelected(true);
        });
    }
    private static CustomTextField field(String hint) {
        var field = new CustomTextField(hint); Theme.style(field); return field;
    }
    private static CustomDateField birthDateField() {
        var field = new CustomDateField();
        field.setDateRange(LocalDate.of(1900, 1, 1), LocalDate.now());
        return field;
    }
    private void set(CustomTextField field, Object value) { field.setText(value == null ? "" : value.toString()); }
    private String text(CustomTextField field) {
        var value = field.getText().trim(); return value.isEmpty() ? null : value;
    }
    private Integer integer(CustomTextField field) {
        var value = text(field);
        try { return value == null ? null : Integer.valueOf(value); }
        catch (NumberFormatException exception) { throw new IllegalArgumentException("L'âge doit être numérique"); }
    }
    private List<Long> selectedAntecedents() {
        return new ArrayList<>(selectedAntecedentIds);
    }
}
