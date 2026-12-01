package ma.dentalPro.cabinet.ui;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.Set;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import ma.dentalPro.cabinet.dto.*;
import ma.dentalPro.cabinet.service.*;
import ma.dentalPro.service.security.authentication.api.AuthService;
import ma.dentalPro.ui.modules.authentication.view.CurrentUserProfilePanel;

public final class WorkspaceFrame extends JFrame {
  private final CabinetService service;
  private final AuthService auth;
  private final Runnable login;
  private final DefaultListModel<Section> navigation = new DefaultListModel<>();
  private final JList<Section> sections = new JList<>(navigation);
  private final JTextField filter = new JTextField(15), doctor = new JTextField(5);
  private final JTextField from = new JTextField(LocalDate.now().toString(), 10),
      to = new JTextField(LocalDate.now().toString(), 10);
  private final JTable table = new JTable();
  private final JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
  private final JLabel counter = new JLabel();
  private final JButton next = new JButton("Suivant"), previous = new JButton("Précédent");
  private int page;
  private final JPanel center = new JPanel(new BorderLayout());
  private JPanel toolbar, period, pages, foot;
  private JLabel doctorLabel;

  private interface Task {
    void run() throws Exception;
  }

  public WorkspaceFrame(CabinetService service, AuthService auth, Runnable login) throws Exception {
    super("DentalSoft • YOU SMILE");
    this.service = service;
    this.auth = auth;
    this.login = login;
    var rights = DatabaseTask.run(this, "Droits du compte", service::roles);
    for (var section : Section.values())
      if (rights.stream().anyMatch(section.roles::contains)) navigation.addElement(section);
    sections.setSelectedIndex(0);
    var header = new JPanel(new BorderLayout());
    header.setBackground(new Color(103, 58, 183));
    header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 12));
    var title = new JLabel("DentalSoft   /   YOU SMILE   ·   " + auth.getCurrentPrincipal().login());
    title.setForeground(Color.WHITE);
    title.setFont(title.getFont().deriveFont(Font.BOLD, 19f));
    header.add(title);
    var links = new JPanel();
    links.setOpaque(false);
    button(
        links,
        "Mon profil",
        () ->
            JOptionPane.showMessageDialog(
                this,
                new CurrentUserProfilePanel(auth, () -> {}),
                "Mon profil",
                JOptionPane.PLAIN_MESSAGE));
    button(links, "Déconnexion", this::logout);
    header.add(links, BorderLayout.EAST);
    toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
    toolbar.add(new JLabel("Rechercher"));
    toolbar.add(filter);
    period = new JPanel(new FlowLayout(FlowLayout.LEFT));
    period.add(new JLabel("Période du"));
    period.add(from);
    period.add(new JLabel("au"));
    period.add(to);
    doctorLabel = new JLabel("Médecin (ID facultatif)");
    period.add(doctorLabel);
    period.add(doctor);
    button(toolbar, "Rechercher", this::first);
    button(period, "Actualiser", this::first);
    filter.addActionListener(e -> safe(this::first));
    var top = new JPanel();
    top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
    top.add(header);
    top.add(toolbar);
    top.add(period);
    add(top, BorderLayout.NORTH);
    table.setRowHeight(27);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    center.add(new JScrollPane(table));
    add(center);
    foot = new JPanel();
    foot.setLayout(new BoxLayout(foot, BoxLayout.Y_AXIS));
    foot.add(actions);
    pages = new JPanel();
    pages.add(previous);
    pages.add(counter);
    pages.add(next);
    foot.add(pages);
    add(foot, BorderLayout.SOUTH);
    previous.addActionListener(
        e ->
            safe(
                () -> {
                  page--;
                  refresh();
                }));
    next.addActionListener(
        e ->
            safe(
                () -> {
                  page++;
                  refresh();
                }));
    sections.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    sections.setFixedCellHeight(30);
    sections.setBackground(new Color(248, 245, 255));
    sections.setSelectionBackground(new Color(103, 58, 183));
    sections.setSelectionForeground(Color.WHITE);
    var side = new JPanel(new BorderLayout());
    side.setPreferredSize(new Dimension(190, 450));
    var image = new ImageIcon(getClass().getResource("/assets/you-smile.png"));
    side.add(
        new JLabel(new ImageIcon(image.getImage().getScaledInstance(88, 88, Image.SCALE_SMOOTH))),
        BorderLayout.NORTH);
    side.add(new JScrollPane(sections));
    add(side, BorderLayout.WEST);
    sections.addListSelectionListener(
        e -> {
          if (!e.getValueIsAdjusting())
            safe(
                () -> {
                  filter.setText("");
                  first();
                });
        });
    addWindowListener(
        new WindowAdapter() {
          public void windowClosing(WindowEvent e) {
            logout();
          }
        });
    setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
    setSize(1120, 700);
    setLocationRelativeTo(null);
    first();
  }

  private JPanel dashboardPanel(DashboardOverview overview) {
    var panel=new JPanel(new BorderLayout(16,20));
    panel.setBackground(new Color(248,247,252));
    panel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
    var top=new JPanel(new BorderLayout(0,16));top.setOpaque(false);
    var heading=new JLabel("L’activité du cabinet");
    heading.setFont(heading.getFont().deriveFont(Font.BOLD,24f));top.add(heading,BorderLayout.NORTH);
    var metrics=new JPanel(new GridLayout(1,overview.metrics().columns().size(),12,0));
    metrics.setOpaque(false);
    var values=overview.metrics().rows().getFirst();
    for(int i=0;i<values.size();i++){
      var cell=new JPanel(new BorderLayout(0,8));cell.setBackground(Color.WHITE);
      cell.setBorder(BorderFactory.createEmptyBorder(16,12,16,12));
      var value=new JLabel(values.get(i));value.setFont(value.getFont().deriveFont(Font.BOLD,25f));
      value.setForeground(new Color(103,58,183));
      cell.add(new JLabel(overview.metrics().columns().get(i)),BorderLayout.NORTH);
      cell.add(value);metrics.add(cell);
    }
    top.add(metrics);panel.add(top,BorderLayout.NORTH);
    var lists=new JPanel(new GridLayout(2,1,0,16));lists.setOpaque(false);
    lists.add(dashboardList("Rendez-vous de la période • 8 premiers",overview.appointments(),"Aucun rendez-vous sur cette période."));
    lists.add(dashboardList("Patients en attente • ordre d’arrivée",overview.waiting(),"Aucun patient en attente."));
    panel.add(lists);return panel;
  }
  private JPanel dashboardList(String title,TablePage data,String empty){
    var panel=new JPanel(new BorderLayout(0,8));panel.setOpaque(false);
    var label=new JLabel(title);label.setFont(label.getFont().deriveFont(Font.BOLD,16f));
    panel.add(label,BorderLayout.NORTH);
    if(data.rows().isEmpty()){
      var message=new JLabel(empty);message.setBorder(BorderFactory.createEmptyBorder(14,12,14,12));
      panel.add(message);
    }else{
      var rows=new JTable(model(data));rows.setRowHeight(28);
      panel.add(new JScrollPane(rows));
    }
    return panel;
  }

  private LocalDate start() {
    return LocalDate.parse(from.getText().trim());
  }

  private LocalDate end() {
    return LocalDate.parse(to.getText().trim());
  }

  private void logout() {
    auth.logout();
    dispose();
    login.run();
  }

  private void safe(Task task) {
    try {
      task.run();
    } catch (Exception e) {
      JOptionPane.showMessageDialog(
          this, DatabaseTask.message(e), "Action refusée", JOptionPane.WARNING_MESSAGE);
    }
  }

  private void button(JPanel panel, String name, Task task) {
    var b = new JButton(name);
    b.addActionListener(e -> safe(task));
    panel.add(b);
  }

  private void first() throws Exception {
    page = 0;
    refresh();
  }

  private void refresh() throws Exception {
    var section = sections.getSelectedValue();
    actions.removeAll();
    table.setModel(new DefaultTableModel());
    if (section == null) return;
    boolean dashboard = section == Section.PILOTAGE;
    toolbar.setVisible(!dashboard);
    period.setVisible(dashboard || section == Section.AGENDA);
    doctor.setVisible(section == Section.AGENDA);
    doctorLabel.setVisible(section == Section.AGENDA);
    foot.setVisible(!dashboard);
    center.removeAll();
    if(dashboard){
      var begin = start(); var finish = end();
      var overview = DatabaseTask.run(this, "Actualisation du tableau de bord",
          () -> service.dashboardOverview(begin, finish));
      center.add(dashboardPanel(overview));
      center.revalidate(); center.repaint(); return;
    }
    center.add(new JScrollPane(table));
    center.revalidate(); center.repaint();
    var rights = DatabaseTask.run(this, "Droits du compte", service::roles);
    var query = filter.getText();
    var start = section == Section.AGENDA ? start() : LocalDate.now();
    var end = section == Section.AGENDA ? end() : LocalDate.now();
    Long practitioner = section != Section.AGENDA || doctor.getText().isBlank() ? null : Long.valueOf(doctor.getText().trim());
    var result =
        DatabaseTask.run(
            this, "Recherche", () -> service.page(section, query, page, start, end, practitioner));
    table.setModel(model(result));
    previous.setEnabled(page > 0);
    next.setEnabled(
        result.rows().size() == 25
            && !DatabaseTask.run(
                    this,
                    "Pagination",
                    () -> service.page(section, query, page + 1, start, end, practitioner))
                .rows()
                .isEmpty());
    counter.setText("Page " + (page + 1));
    for (var op : Operation.values())
      if (op.section == section && rights.stream().anyMatch(op.roles::contains))
        button(actions, op.title, () -> form(op));
    if (section == Section.PATIENTS)
      button(
          actions,
          "Historique du patient",
          () -> {
            int selected = table.getSelectedRow();
            if (selected < 0) throw new IllegalArgumentException("Sélectionnez un patient.");
            var tabs = new JTabbedPane();
            var id = Long.parseLong(table.getValueAt(selected, 0).toString());
            for (var entry :
                DatabaseTask.run(this, "Chargement du dossier", () -> service.patientHistory(id))
                    .entrySet())
              tabs.addTab(
                  entry.getKey(),
                  entry.getKey().equals("Schéma dentaire")
                      ? odontogram(entry.getValue())
                      : new JScrollPane(new JTable(model(entry.getValue()))));
            tabs.setPreferredSize(new Dimension(880, 340));
            JOptionPane.showMessageDialog(
                this,
                tabs,
                "Historique • " + table.getValueAt(selected, 1),
                JOptionPane.PLAIN_MESSAGE);
          });
    boolean printable =
        Set.of(Section.ORDONNANCES, Section.CERTIFICATS).contains(section)
            || (rights.contains("S")
                && Set.of(Section.FACTURES, Section.ENCAISSEMENTS).contains(section));
    if (printable)
      button(
          actions,
          "Aperçu et impression",
          () -> {
            int row = table.getSelectedRow();
            if (row < 0) throw new IllegalArgumentException("Sélectionnez un document.");
            long id = Long.parseLong(table.getValueAt(row, 0).toString());
            preview(
                section.title,
                DatabaseTask.run(this, "Document", () -> service.document(section, id)),
                true);
          });
    actions.revalidate();
    actions.repaint();
  }

  private DefaultTableModel model(TablePage data) {
    var m =
        new DefaultTableModel(data.columns().toArray(), 0) {
          public boolean isCellEditable(int r, int c) {
            return false;
          }
        };
    data.rows().forEach(row -> m.addRow(row.toArray()));
    return m;
  }

  private JPanel odontogram(TablePage data) {
    var panel = new JPanel(new BorderLayout());
    var teeth = new JPanel(new GridLayout(2, 16, 2, 2));
    var list = new JTable(model(data));
    String[] order =
        ("18 17 16 15 14 13 12 11 21 22 23 24 25 26 27 28 "
                + "48 47 46 45 44 43 42 41 31 32 33 34 35 36 37 38")
            .split(" ");
    for (String tooth : order) {
      var button = new JButton(tooth);
      var rows = data.rows().stream().filter(r -> r.getFirst().equals(tooth)).toList();
      button.setToolTipText("Dent " + tooth + " — " + rows.size() + " intervention(s)");
      if (!rows.isEmpty()) button.setFont(button.getFont().deriveFont(Font.BOLD));
      button.addActionListener(e -> list.setModel(model(new TablePage(data.columns(), rows))));
      teeth.add(button);
    }
    var reset = new JButton("Toutes les interventions");
    reset.addActionListener(e -> list.setModel(model(data)));
    panel.add(teeth, BorderLayout.NORTH);
    panel.add(new JScrollPane(list));
    panel.add(reset, BorderLayout.SOUTH);
    return panel;
  }

  private void preview(String title, TablePage data, boolean printable) throws Exception {
    var t = new JTable(model(data));
    t.setRowHeight(26);
    var pane = new JScrollPane(t);
    pane.setPreferredSize(new Dimension(900, 180));
    if (!printable) {
      JOptionPane.showMessageDialog(this, pane, title, JOptionPane.PLAIN_MESSAGE);
      return;
    }
    var paper = new JTextPane();
    paper.setContentType("text/html");
    paper.setEditable(false);
    var h =
        new StringBuilder("<html><body style='font-family:sans-serif;color:#221b33;margin:22px'>");
    var first = data.rows().getFirst();
    h.append("<h1>")
        .append(escape(value(data, first, "Cabinet")))
        .append("</h1><p>")
        .append(escape(value(data, first, "Adresse")))
        .append("</p><hr><h2>")
        .append(escape(title))
        .append(" n° ")
        .append(escape(first.getFirst()))
        .append("</h2><p>Patient : ")
        .append(escape(value(data, first, "Prénom")))
        .append(" ")
        .append(escape(value(data, first, "Nom")))
        .append("</p>");
    for (String field :
        java.util.List.of(
            "Émission",
            "Date",
            "Signataire",
            "Début",
            "Fin",
            "Jours",
            "Motif",
            "Référence",
            "Facture",
            "Montant",
            "Total",
            "Reste")) {
      String val = value(data, first, field);
      if (!val.isEmpty())
        h.append("<p><b>")
            .append(field)
            .append("</b> : ")
            .append(escape(val))
            .append(Set.of("Montant", "Total", "Reste").contains(field) ? " MAD" : "")
            .append("</p>");
    }
    var columns =
        java.util.List.of(
                "Acte", "Quantité", "Prix", "Médicament", "Instructions", "Fréquence", "Durée")
            .stream()
            .filter(data.columns()::contains)
            .toList();
    if (!columns.isEmpty()) {
      h.append("<table cellpadding=6><tr>");
      for (String name : columns) h.append("<th>").append(name).append("</th>");
      h.append("</tr>");
      for (var row : data.rows()) {
        h.append("<tr>");
        for (String name : columns)
          h.append("<td>").append(escape(value(data, row, name))).append("</td>");
        h.append("</tr>");
      }
      h.append("</table>");
    }
    paper.setText(h.append("</body></html>").toString());
    paper.setCaretPosition(0);
    var preview = new JScrollPane(paper);
    preview.setPreferredSize(new Dimension(680, 460));
    int choice =
        JOptionPane.showOptionDialog(
            this,
            preview,
            title,
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            new String[] {"Imprimer", "Fermer"},
            "Fermer");
    if (choice == 0) paper.print();
  }

  private static String value(TablePage data, java.util.List<String> row, String field) {
    int i = data.columns().indexOf(field);
    return i < 0 ? "" : row.get(i);
  }

  private static String escape(String text) {
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }

  private void choose(Section section, JTextField destination) throws Exception {
    String query =
        JOptionPane.showInputDialog(
            this,
            "Nom, identifiant ou texte à rechercher",
            section.title,
            JOptionPane.QUESTION_MESSAGE);
    if (query == null) return;
    int index = 0;
    while (true) {
      int current = index;
      var data =
          DatabaseTask.run(
              this,
              "Recherche",
              () -> service.page(section, query, current, LocalDate.now(), LocalDate.now(), null));
      var choices = new JTable(model(data));
      choices.setRowSelectionAllowed(true);
      if (!data.rows().isEmpty()) choices.setRowSelectionInterval(0, 0);
      var pane = new JScrollPane(choices);
      pane.setPreferredSize(new Dimension(760, 220));
      var options = new java.util.ArrayList<String>();
      options.add("Choisir");
      if (index > 0) options.add("Précédent");
      if (data.rows().size() == 25) options.add("Suivant");
      options.add("Fermer");
      int answer =
          JOptionPane.showOptionDialog(
              this,
              pane,
              section.title + " • page " + (index + 1),
              JOptionPane.DEFAULT_OPTION,
              JOptionPane.PLAIN_MESSAGE,
              null,
              options.toArray(),
              "Choisir");
      if (answer < 0) return;
      switch (options.get(answer)) {
        case "Suivant" -> index++;
        case "Précédent" -> index--;
        case "Choisir" -> {
          if (choices.getSelectedRow() >= 0)
            destination.setText(choices.getValueAt(choices.getSelectedRow(), 0).toString());
          return;
        }
        default -> {
          return;
        }
      }
    }
  }

  private void form(Operation op) throws Exception {
    var fields = new JComponent[op.fields.size()];
    var grid = new JPanel(new GridLayout(0, 2, 8, 8));
    for (int i = 0; i < fields.length; i++) {
      String label = op.fields.get(i);
      String[] parts = label.split(":", 2);
      boolean choice = parts.length == 2 && parts[1].contains("/");
      grid.add(new JLabel(choice ? parts[0] : label));
      fields[i] =
          choice
              ? new JComboBox<>(parts[1].split("/"))
              : label.equals("Mot de passe") ? new JPasswordField(22) : new JTextField(22);
      Section lookup =
          switch (label) {
            case "ID patient" -> Section.PATIENTS;
            case "ID médecin" -> Section.MEDECINS;
            case "ID dossier" -> Section.DOSSIERS;
            case "ID acte" -> Section.ACTES;
            case "ID médicament" -> Section.MEDICAMENTS;
            case "ID consultation" ->
                op == Operation.BILL ? Section.AFACTURER : Section.CONSULTATIONS;
            case "Numéro facture" -> Section.FACTURES;
            default -> null;
          };
      if (lookup != null && fields[i] instanceof JTextField text) {
        var lookupPanel = new JPanel(new BorderLayout());
        lookupPanel.add(text);
        var search = new JButton("Choisir…");
        lookupPanel.add(search, BorderLayout.EAST);
        search.addActionListener(e -> safe(() -> choose(lookup, text)));
        grid.add(lookupPanel);
      } else grid.add(fields[i]);
    }
    int selected = table.getSelectedRow();
    if (selected >= 0) {
      int[] columns =
          switch (op) {
            case EDIT_PATIENT -> new int[] {0, 1, 2, 3, 4, 5, 6};
            case USER_EDIT -> new int[] {0, 2, 3, 4};
            case NOTE -> new int[] {0, 5};
            case MOVE -> new int[] {0, 4, 5};
            case PRICE -> new int[] {0, 2};
            case CERT_EDIT -> new int[] {0, 4, 5, 6};
            case RX_EDIT -> new int[] {0, 7, 5, 8, 9};
            case ARCHIVE,
                STATE,
                CLOSE,
                DRUG_STATE,
                RX_LINE,
                RX_OK,
                CERT_OK,
                BILL,
                VALIDATE,
                CANCEL,
                PAY,
                ENABLE,
                ROLE_ADD,
                ROLE_DEL,
                RISK ->
                new int[] {0};
            default -> new int[0];
          };
      for (int i = 0; i < columns.length; i++)
        if (fields[i] instanceof JTextField field)
          field.setText(String.valueOf(table.getValueAt(selected, columns[i])));
    }
    while (JOptionPane.showConfirmDialog(
            this, grid, op.title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
        == JOptionPane.OK_OPTION) {
      String[] values = new String[fields.length];
      for (int i = 0; i < fields.length; i++)
        values[i] =
            fields[i] instanceof JComboBox<?> c
                ? String.valueOf(c.getSelectedItem())
                : ((JTextField) fields[i]).getText();
      try {
        var request = new CabinetRequest(op, java.util.List.of(values));
        String result = DatabaseTask.run(this, op.title, () -> service.execute(request));
        JOptionPane.showMessageDialog(this, result);
        break;
      } catch (Exception e) {
        JOptionPane.showMessageDialog(
            this, DatabaseTask.message(e), "Vérifiez la saisie", JOptionPane.WARNING_MESSAGE);
      }
    }
    first();
  }
}
