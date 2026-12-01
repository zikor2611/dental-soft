# -*- coding: utf-8 -*-
"""Build a diagrams.net (.drawio) UML model for DentalSoft."""
from __future__ import annotations

import html
from pathlib import Path
from xml.sax.saxutils import escape

OUT = Path(__file__).with_name("DentalSoft-UML.drawio")

NAVY = "#1B3A4B"
LINE = f"strokeColor={NAVY};fontColor={NAVY};"
FILL_UC = "fillColor=#D6E3F0;"
FILL_CLS = "fillColor=#F7F4EF;"
FILL_ENUM = "fillColor=#EEE6D8;"
FILL_ACT = "fillColor=#FFFFFF;"


class Model:
    def __init__(self, name, w, h):
        self.name = name
        self.w = w
        self.h = h
        self.cells = []
        self.n = 2

    def id(self) -> str:
        i = str(self.n)
        self.n += 1
        return i

    def vertex(self, value, style, x, y, w, h, parent="1") -> str:
        i = self.id()
        self.cells.append(
            f'<mxCell id="{i}" value="{escape(value)}" style="{style}" vertex="1" parent="{parent}">'
            f'<mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry"/>'
            f"</mxCell>"
        )
        return i

    def vertex_html(self, value_html, style, x, y, w, h, parent="1") -> str:
        i = self.id()
        val = html.escape(value_html, quote=True)
        self.cells.append(
            f'<mxCell id="{i}" value="{val}" style="{style}" vertex="1" parent="{parent}">'
            f'<mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry"/>'
            f"</mxCell>"
        )
        return i

    def child(self, parent, value, style, y, h, w) -> str:
        i = self.id()
        self.cells.append(
            f'<mxCell id="{i}" value="{escape(value)}" style="{style}" vertex="1" parent="{parent}">'
            f'<mxGeometry y="{y}" width="{w}" height="{h}" as="geometry"/>'
            f"</mxCell>"
        )
        return i

    def edge(self, source, target, style, label="") -> str:
        i = self.id()
        val = escape(label)
        self.cells.append(
            f'<mxCell id="{i}" value="{val}" style="{style}" edge="1" parent="1" source="{source}" target="{target}">'
            f'<mxGeometry relative="1" as="geometry"/>'
            f"</mxCell>"
        )
        return i

    def edge_mult(self, source, target, style, src_m, tgt_m, mid="") -> str:
        e = self.edge(source, target, style, mid)
        for text, dx, dy in ((src_m, -12, -10), (tgt_m, 12, -10)):
            if not text:
                continue
            i = self.id()
            self.cells.append(
                f'<mxCell id="{i}" value="{escape(text)}" style="edgeLabel;html=1;align=center;fontSize=10;fontColor={NAVY};" '
                f'vertex="1" connectable="0" parent="{e}">'
                f'<mxGeometry relative="1" as="geometry"><mxPoint as="offset" x="{dx}" y="{dy}"/></mxGeometry>'
                f"</mxCell>"
            )
        return e

    def xml(self) -> str:
        body = "\n".join(self.cells)
        return (
            f'<diagram id="{escape(self.name)}" name="{escape(self.name)}">'
            f'<mxGraphModel dx="1200" dy="800" grid="1" gridSize="10" guides="1" tooltips="1" connect="1" '
            f'arrows="1" fold="1" page="1" pageScale="1" pageWidth="{self.w}" pageHeight="{self.h}" math="0" shadow="0">'
            f"<root><mxCell id=\"0\"/><mxCell id=\"1\" parent=\"0\"/>{body}</root></mxGraphModel></diagram>"
        )


def uml_class(m: Model, title, attrs, x, y, w=210, stereotype=None, fill=FILL_CLS):
    header = 28 if not stereotype else 42
    h = header + 8 + 18 * len(attrs) + 8
    label = title if not stereotype else f"«{stereotype}»\n{title}"
    style = (
        "swimlane;fontStyle=1;align=center;verticalAlign=middle;childLayout=stackLayout;"
        "horizontal=1;startSize=%d;horizontalStack=0;resizeParent=1;resizeParentMax=0;"
        "resizeLast=0;collapsible=0;marginBottom=0;html=1;whiteSpace=wrap;"
        "fontFamily=Calibri;fontSize=12;%s%sstrokeWidth=1.2;" % (header, fill, LINE)
    )
    cid = m.vertex(label, style, x, y, w, h)
    sep = (
        "line;strokeWidth=1;fillColor=none;align=left;verticalAlign=middle;spacingTop=-1;"
        "spacingLeft=3;spacingRight=3;rotatable=0;labelPosition=right;points=[];"
        f"portConstraint=eastwest;{LINE}"
    )
    attr_s = (
        "text;strokeColor=none;fillColor=none;align=left;verticalAlign=middle;spacingLeft=6;"
        "spacingRight=4;overflow=hidden;rotatable=0;points=[[0,0.5],[1,0.5]];"
        "portConstraint=eastwest;whiteSpace=wrap;html=1;fontSize=10;fontFamily=Calibri;"
        f"fontColor={NAVY};"
    )
    yoff = header
    m.child(cid, "", sep, yoff, 8, w)
    yoff += 8
    for a in attrs:
        m.child(cid, a, attr_s, yoff, 18, w)
        yoff += 18
    return cid


def use_case_page() -> Model:
    m = Model("1. Cas d'utilisation", 1650, 1080)
    m.vertex(
        "DentalSoft",
        f"rounded=0;whiteSpace=wrap;html=1;verticalAlign=top;align=center;spacingTop=10;"
        f"fillColor=#FFFFFF;{LINE}strokeWidth=2.2;fontStyle=1;fontSize=18;fontFamily=Calibri;dashed=0;",
        300, 40, 1040, 1000,
    )
    actor = (
        f"shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;"
        f"{FILL_ACT}{LINE}fontSize=12;fontStyle=1;fontFamily=Calibri;"
    )
    a_user = m.vertex("Utilisateur", actor, 70, 470, 40, 80)
    a_sec = m.vertex("Secrétaire", actor, 70, 160, 40, 80)
    a_den = m.vertex("Dentiste", actor, 70, 780, 40, 80)
    a_adm = m.vertex("Administrateur", actor, 1480, 470, 40, 80)

    gen = f"endArrow=block;endFill=0;html=1;{LINE}strokeWidth=1.4;exitX=0.5;exitY=1;entryX=0.5;entryY=0;"
    m.edge(a_sec, a_user, gen.replace("exitY=1;entryX=0.5;entryY=0;", ""))
    m.edge(a_den, a_user, f"endArrow=block;endFill=0;html=1;{LINE}strokeWidth=1.4;")
    m.edge(a_adm, a_user, f"endArrow=block;endFill=0;html=1;{LINE}strokeWidth=1.4;dashed=0;")

    uc_s = (
        f"ellipse;whiteSpace=wrap;html=1;{FILL_UC}{LINE}fontSize=11;fontFamily=Calibri;"
        "fontStyle=0;strokeWidth=1.2;"
    )

    def uc(label, x, y, w=190, h=58):
        return m.vertex(label, uc_s, x, y, w, h)

    uc_auth = uc("S'authentifier", 720, 80, 200, 56)
    uc_users = uc("Gérer les utilisateurs", 1120, 160)
    uc_cat = uc("Gérer le catalogue d'actes", 1120, 250)
    uc_dash = uc("Consulter le tableau de bord", 720, 160, 220, 56)

    uc_pat = uc("Gérer les patients", 360, 280)
    uc_search = uc("Rechercher un patient", 360, 370)
    uc_dos = uc("Consulter le dossier patient", 360, 460, 210, 58)

    uc_plan = uc("Planifier un rendez-vous", 640, 340, 210, 58)
    uc_mod = uc("Modifier / reporter un RDV", 640, 430, 210, 58)
    uc_ann = uc("Annuler un RDV", 640, 520)
    uc_pln = uc("Consulter le planning", 890, 340)
    uc_hon = uc("Marquer honoré / absent", 890, 430, 200, 58)

    uc_cons = uc("Saisir une consultation", 640, 650, 210, 58)
    uc_act = uc("Ajouter des actes", 890, 650)

    uc_fac = uc("Émettre une facture", 640, 790)
    uc_pay = uc("Enregistrer un paiement", 890, 790, 200, 58)

    assoc = f"endArrow=none;html=1;{LINE}strokeWidth=1;rounded=0;"
    # inherited via Utilisateur
    for t in (uc_auth, uc_dash, uc_pln, uc_dos):
        m.edge(a_user, t, assoc)
    for t in (uc_pat, uc_search, uc_plan, uc_mod, uc_ann, uc_hon, uc_fac, uc_pay):
        m.edge(a_sec, t, assoc)
    for t in (uc_search, uc_plan, uc_mod, uc_ann, uc_hon, uc_cons, uc_act, uc_fac):
        m.edge(a_den, t, assoc)
    for t in (uc_users, uc_cat, uc_pat):
        m.edge(a_adm, t, assoc)

    inc = (
        f"endArrow=open;endFill=0;dashed=1;html=1;strokeColor=#5C6B73;fontColor=#5C6B73;"
        "fontSize=10;fontFamily=Calibri;strokeWidth=1.1;"
    )
    ext = inc
    m.edge(uc_plan, uc_search, inc, "«include»")
    m.edge(uc_cons, uc_hon, inc, "«include»")
    m.edge(uc_cons, uc_dos, inc, "«include»")
    m.edge(uc_fac, uc_cons, inc, "«include»")
    m.edge(uc_mod, uc_plan, ext, "«extend»")
    m.edge(uc_pay, uc_fac, ext, "«extend»")

    m.vertex(
        "Généralisation d'acteurs : Secrétaire, Dentiste et Administrateur héritent de Utilisateur.\n"
        "Les associations vers S'authentifier, Planning, Dossier et Tableau de bord sont donc communes.",
        f"shape=note;whiteSpace=wrap;html=1;size=14;fillColor=#FFF8E7;strokeColor=#C4A35A;"
        f"fontColor={NAVY};align=left;spacing=8;fontSize=10;fontFamily=Calibri;",
        360, 900, 520, 90,
    )
    return m


def class_page() -> Model:
    m = Model("2. Diagramme de classes", 1900, 1280)
    m.vertex(
        "Diagramme de classes — modèle métier DentalSoft (V1)",
        f"text;html=1;strokeColor=none;fillColor=none;align=left;fontStyle=1;fontSize=16;fontFamily=Calibri;fontColor={NAVY};",
        40, 20, 700, 30,
    )

    c_user = uml_class(
        m, "Utilisateur",
        ["- id: Long", "- nom: String", "- prenom: String", "- email: String", "- motDePasseHash: String",
         "- telephone: String", "- role: Role", "- specialite: String", "- actif: boolean"],
        40, 80,
    )
    c_role = uml_class(m, "Role", ["ADMIN", "DENTISTE", "SECRETAIRE"], 40, 430, 180, "enumeration", FILL_ENUM)
    c_sexe = uml_class(m, "Sexe", ["F", "M", "AUTRE", "NON_RENSEIGNE"], 40, 600, 180, "enumeration", FILL_ENUM)

    c_pat = uml_class(
        m, "Patient",
        ["- id: Long", "- nom: String", "- prenom: String", "- dateNaissance: LocalDate", "- sexe: Sexe",
         "- cin: String [0..1]", "- telephone: String", "- email: String", "- adresse: String",
         "- groupeSanguin: String", "- allergies: String", "- antecedents: String", "- actif: boolean"],
        300, 80, 230,
    )

    c_rdv = uml_class(
        m, "RendezVous",
        ["- id: Long", "- debut: LocalDateTime", "- fin: LocalDateTime", "- motif: String",
         "- statut: StatutRdv", "- motifAnnulation: String"],
        600, 120, 220,
    )
    c_st_rdv = uml_class(
        m, "StatutRdv",
        ["PLANIFIE", "CONFIRME", "HONORE", "ABSENT", "ANNULE"],
        600, 430, 200, "enumeration", FILL_ENUM,
    )

    c_cons = uml_class(
        m, "Consultation",
        ["- id: Long", "- date: LocalDateTime", "- motif: String", "- diagnostic: String",
         "- observations: String", "- prescription: String"],
        900, 120, 220,
    )

    c_la = uml_class(
        m, "LigneActe",
        ["- id: Long", "- dentFdi: String [0..1]", "- quantite: int", "- prixUnitaire: BigDecimal",
         "- remarque: String"],
        1180, 80, 220,
    )
    c_acte = uml_class(
        m, "Acte",
        ["- id: Long", "- code: String", "- libelle: String", "- categorie: String",
         "- prixUnitaire: BigDecimal", "- dureeEstimeeMin: int", "- actif: boolean"],
        1180, 320, 220,
    )

    c_fac = uml_class(
        m, "Facture",
        ["- id: Long", "- numero: String", "- dateEmission: LocalDate", "- montantTotal: BigDecimal",
         "- statut: StatutFacture"],
        1480, 80, 230,
    )
    c_lf = uml_class(
        m, "LigneFacture",
        ["- id: Long", "- designation: String", "- dentFdi: String [0..1]", "- quantite: int",
         "- prixUnitaire: BigDecimal", "- montantLigne: BigDecimal"],
        1480, 330, 230,
    )
    c_pay = uml_class(
        m, "Paiement",
        ["- id: Long", "- date: LocalDateTime", "- montant: BigDecimal", "- mode: ModePaiement",
         "- reference: String"],
        1480, 580, 230,
    )
    c_st_fa = uml_class(
        m, "StatutFacture",
        ["EMISE", "PARTIELLEMENT_PAYEE", "PAYEE", "ANNULEE"],
        1180, 620, 220, "enumeration", FILL_ENUM,
    )
    c_mode = uml_class(
        m, "ModePaiement",
        ["ESPECES", "CARTE", "CHEQUE", "VIREMENT"],
        1180, 860, 220, "enumeration", FILL_ENUM,
    )
    c_aud = uml_class(
        m, "JournalAudit",
        ["- id: Long", "- date: Instant", "- action: String", "- entite: String",
         "- entiteId: Long", "- details: String"],
        300, 560, 230,
    )

    assoc = f"endArrow=none;html=1;{LINE}rounded=0;strokeWidth=1;"
    dep = f"endArrow=open;endFill=0;dashed=1;html=1;{LINE}strokeWidth=1;"
    comp = f"startArrow=diamondThin;startFill=1;endArrow=none;html=1;{LINE}strokeWidth=1.2;"
    agg = f"startArrow=diamondThin;startFill=0;endArrow=none;html=1;{LINE}strokeWidth=1;"

    m.edge_mult(c_user, c_rdv, assoc, "1", "0..*", "praticien")
    m.edge_mult(c_pat, c_rdv, assoc, "1", "0..*", "")
    m.edge_mult(c_rdv, c_cons, assoc, "1", "0..1", "")
    m.edge_mult(c_pat, c_cons, assoc, "1", "0..*", "")
    m.edge_mult(c_user, c_cons, assoc, "1", "0..*", "praticien")
    m.edge_mult(c_cons, c_la, comp, "1", "1..*", "")
    m.edge_mult(c_acte, c_la, assoc, "1", "0..*", "")
    m.edge_mult(c_cons, c_fac, assoc, "0..1", "0..1", "")
    m.edge_mult(c_pat, c_fac, assoc, "1", "0..*", "")
    m.edge_mult(c_user, c_fac, assoc, "1", "0..*", "emisePar")
    m.edge_mult(c_fac, c_lf, comp, "1", "1..*", "")
    m.edge_mult(c_fac, c_pay, agg, "1", "0..*", "")
    m.edge_mult(c_user, c_aud, assoc, "0..1", "0..*", "auteur")
    m.edge(c_user, c_role, dep)
    m.edge(c_pat, c_sexe, dep)
    m.edge(c_rdv, c_st_rdv, dep)
    m.edge(c_fac, c_st_fa, dep)
    m.edge(c_pay, c_mode, dep)

    m.vertex(
        "Contraintes :\n"
        "• RendezVous.fin > debut\n"
        "• Pas de chevauchement de RDV non annulés pour un même praticien (règle service)\n"
        "• Consultation.rendezVous unique\n"
        "• Σ paiements ≤ montantTotal (facture non annulée)\n"
        "• email utilisateur unique ; numero facture unique ; CIN unique si renseignée",
        f"shape=note;whiteSpace=wrap;html=1;size=16;fillColor=#FFF8E7;strokeColor=#C4A35A;"
        f"fontColor={NAVY};align=left;spacing=10;fontSize=11;fontFamily=Calibri;",
        40, 900, 540, 180,
    )
    return m


def seq_lifelines(m: Model, names, y0=80, x0=80, gap=210, head_h=50, life_h=780):
    ids = []
    life_style = (
        "shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;html=1;container=0;"
        "collapsible=0;recursiveResize=0;outlineConnect=0;fontFamily=Calibri;fontSize=11;"
        f"fontStyle=1;{FILL_ACT}{LINE}strokeWidth=1.2;"
    )
    for i, name in enumerate(names):
        x = x0 + i * gap
        ids.append(m.vertex(name, life_style, x, y0, 160, life_h + head_h))
    return ids


def seq_msg(m: Model, src, tgt, y, text, dashed=False, async_=False):
    arrow = "open" if dashed else "block"
    fill = "0" if dashed else "1"
    dash = "dashed=1;" if dashed else "dashed=0;"
    style = (
        f"html=1;verticalAlign=bottom;endArrow={arrow};endFill={fill};{dash}"
        f"{LINE}strokeWidth=1.1;fontSize=10;fontFamily=Calibri;align=center;"
    )
    i = m.id()
    m.cells.append(
        f'<mxCell id="{i}" value="{escape(text)}" style="{style}" edge="1" parent="1" source="{src}" target="{tgt}">'
        f'<mxGeometry relative="1" as="geometry"><mxPoint x="0" y="{y}" as="offset"/></mxGeometry>'
        f"</mxCell>"
    )
    return i


def seq_page_rdv() -> Model:
    m = Model("3. Sequence - Planifier un RDV", 1880, 1100)
    m.vertex(
        "UC20 — Planifier un rendez-vous  |  Acteur : Secrétaire",
        f"text;html=1;strokeColor=none;fillColor=none;align=left;fontStyle=1;fontSize=16;fontFamily=Calibri;fontColor={NAVY};",
        40, 16, 900, 28,
    )
    names = [
        "Secrétaire",
        "Vue\nThymeleaf",
        "RendezVous\nController",
        "Spring\nSecurity",
        "RendezVous\nService",
        "Patient\nRepository",
        "RendezVous\nRepository",
        "MySQL",
    ]
    L = seq_lifelines(m, names, y0=60, x0=40, gap=228, head_h=56, life_h=920)

    # messages as edges between lifelines — draw.io umlLifeline uses the head as connection
    # Using explicit edges with absolute points is more reliable for sequence y positions.
    def msg(a, b, y, label, dashed=False):
        arrow = "open" if dashed else "block"
        fill = "0" if dashed else "1"
        dash = "dashed=1;" if dashed else ""
        style = (
            f"edgeStyle=none;orthogonal=0;endArrow={arrow};endFill={fill};{dash}html=1;"
            f"verticalAlign=bottom;fontSize=10;fontFamily=Calibri;{LINE}strokeWidth=1.15;"
        )
        i = m.id()
        x1 = 40 + a * 228 + 80
        x2 = 40 + b * 228 + 80
        m.cells.append(
            f'<mxCell id="{i}" value="{escape(label)}" style="{style}" edge="1" parent="1">'
            f'<mxGeometry relative="1" as="geometry">'
            f'<mxPoint x="{x1}" y="{y}" as="sourcePoint"/>'
            f'<mxPoint x="{x2}" y="{y}" as="targetPoint"/>'
            f"</mxGeometry></mxCell>"
        )

    def frame(title, x, y, w, h):
        m.vertex(
            title,
            "shape=umlFrame;whiteSpace=wrap;html=1;width=60;height=30;boundedLbl=1;verticalAlign=middle;"
            f"align=left;spacingLeft=5;fillColor=none;{LINE}fontSize=11;fontStyle=1;fontFamily=Calibri;strokeWidth=1.2;dashed=0;",
            x, y, w, h,
        )

    msg(0, 1, 160, "1. Saisit patient, praticien, créneau, motif")
    msg(1, 2, 200, "2. POST /rendez-vous")
    msg(2, 3, 240, "3. Vérifie rôle SECRETAIRE / DENTISTE")
    msg(3, 2, 275, "4. Autorisé", dashed=True)

    frame("alt  [formulaire invalide]", 250, 310, 1180, 90)
    msg(2, 1, 360, "5a. Redisplay + erreurs de validation", dashed=True)

    msg(2, 4, 430, "5. creer(form)")
    msg(4, 5, 470, "6. findById(patientId)")
    msg(5, 7, 505, "7. SELECT patient")
    msg(7, 5, 540, "8. ligne patient", dashed=True)
    msg(5, 4, 575, "9. Patient", dashed=True)

    frame("alt  [patient inactif / introuvable]", 250, 600, 1180, 80)
    msg(4, 2, 645, "10a. PatientInconnuException")
    msg(2, 1, 670, "11a. Message métier", dashed=True)

    msg(4, 6, 710, "10. existsChevauchement(praticien, debut, fin)")
    msg(6, 7, 745, "11. SELECT conflits")
    msg(7, 6, 780, "12. 0..n", dashed=True)

    frame("alt  [créneau occupé]      [créneau libre]", 250, 810, 1500, 150)
    msg(4, 2, 860, "13a. CreneauOccupeException")
    msg(2, 1, 890, "14a. « Créneau déjà occupé »", dashed=True)
    msg(4, 6, 860, "13. save(rdv PLANIFIE)")
    msg(6, 7, 895, "14. INSERT rendez_vous")
    msg(7, 6, 925, "15. id", dashed=True)
    msg(4, 2, 955, "16. rdv créé", dashed=True)
    msg(2, 1, 990, "17. Redirect planning + succès", dashed=True)

    m.vertex(
        "Règle de conflit appliquée dans RendezVousService (transaction), pas dans la vue.",
        f"shape=note;whiteSpace=wrap;html=1;size=14;fillColor=#FFF8E7;strokeColor=#C4A35A;"
        f"fontColor={NAVY};align=left;spacing=8;fontSize=10;fontFamily=Calibri;",
        40, 1020, 560, 50,
    )
    return m


def seq_page_facture() -> Model:
    m = Model("4. Sequence - Emmettre une facture", 1600, 980)
    m.vertex(
        "UC40 — Émettre une facture  |  Acteur : Secrétaire  |  Précondition : consultation avec actes",
        f"text;html=1;strokeColor=none;fillColor=none;align=left;fontStyle=1;fontSize=16;fontFamily=Calibri;fontColor={NAVY};",
        40, 16, 1200, 28,
    )
    names = [
        "Secrétaire",
        "Facture\nController",
        "Facture\nService",
        "Consultation\nService",
        "Facture\nRepository",
        "MySQL",
    ]
    seq_lifelines(m, names, y0=60, x0=70, gap=250, head_h=56, life_h=800)

    def msg(a, b, y, label, dashed=False):
        arrow = "open" if dashed else "block"
        fill = "0" if dashed else "1"
        dash = "dashed=1;" if dashed else ""
        style = (
            f"edgeStyle=none;orthogonal=0;endArrow={arrow};endFill={fill};{dash}html=1;"
            f"verticalAlign=bottom;fontSize=10;fontFamily=Calibri;{LINE}strokeWidth=1.15;"
        )
        i = m.id()
        x1 = 70 + a * 250 + 80
        x2 = 70 + b * 250 + 80
        m.cells.append(
            f'<mxCell id="{i}" value="{escape(label)}" style="{style}" edge="1" parent="1">'
            f'<mxGeometry relative="1" as="geometry">'
            f'<mxPoint x="{x1}" y="{y}" as="sourcePoint"/>'
            f'<mxPoint x="{x2}" y="{y}" as="targetPoint"/>'
            f"</mxGeometry></mxCell>"
        )

    def frame(title, x, y, w, h):
        m.vertex(
            title,
            "shape=umlFrame;whiteSpace=wrap;html=1;width=80;height=30;boundedLbl=1;verticalAlign=middle;"
            f"align=left;spacingLeft=5;fillColor=none;{LINE}fontSize=11;fontStyle=1;fontFamily=Calibri;strokeWidth=1.2;",
            x, y, w, h,
        )

    msg(0, 1, 160, "1. POST /consultations/{id}/facture")
    msg(1, 2, 205, "2. emettrePourConsultation(id)")
    msg(2, 3, 250, "3. getAvecLignes(id)")
    msg(3, 5, 295, "4. SELECT consultation + lignes_actes")
    msg(5, 3, 340, "5. agrégat", dashed=True)
    msg(3, 2, 385, "6. Consultation", dashed=True)

    frame("alt  [facture déjà émise]   [sans acte]   [ok]", 200, 430, 1280, 430)
    msg(2, 1, 490, "7a. FactureDejaEmiseException")
    msg(1, 0, 530, "8a. Redirection vers facture existante", dashed=True)
    msg(2, 1, 580, "7b. ConsultationSansActeException")
    msg(1, 0, 620, "8b. Erreur métier", dashed=True)
    msg(2, 2, 670, "7. Copie des lignes, total, numéro")
    msg(2, 4, 715, "8. save(facture EMISE + lignes)")
    msg(4, 5, 760, "9. INSERT facture, ligne_facture")
    msg(5, 4, 800, "10. ok", dashed=True)
    msg(2, 1, 840, "11. Facture", dashed=True)
    msg(1, 0, 880, "12. Vue facture + impression", dashed=True)
    return m


def er_page() -> Model:
    m = Model("5. Schema base de donnees", 1750, 1100)
    m.vertex(
        "Schéma relationnel MySQL — clés primaires, étrangères et cardinalités",
        f"text;html=1;strokeColor=none;fillColor=none;align=left;fontStyle=1;fontSize=16;fontFamily=Calibri;fontColor={NAVY};",
        40, 16, 900, 28,
    )

    def entity(title, fields, x, y, w=230):
        rows = "<br/>".join(html.escape(f) for f in fields)
        val = f"<b>{html.escape(title)}</b><hr/>{rows}"
        style = (
            "rounded=0;whiteSpace=wrap;html=1;align=left;verticalAlign=top;spacingLeft=8;spacingTop=6;"
            f"fontFamily=Calibri;fontSize=10;{FILL_CLS}{LINE}strokeWidth=1.3;"
        )
        return m.vertex_html(val, style, x, y, w, 28 + 16 * len(fields) + 16)

    e_user = entity("UTILISATEUR", ["PK id", "UK email", "mot_de_passe_hash", "role", "actif"], 40, 70, 210)
    e_pat = entity("PATIENT", ["PK id", "UK cin (nullable)", "nom, prenom", "telephone", "allergies", "actif"], 40, 280, 210)
    e_rdv = entity("RENDEZ_VOUS", ["PK id", "FK patient_id", "FK praticien_id", "FK cree_par_id", "debut, fin", "statut"], 340, 160, 230)
    e_cons = entity("CONSULTATION", ["PK id", "UK FK rendez_vous_id", "FK patient_id", "FK praticien_id", "diagnostic"], 650, 160, 240)
    e_acte = entity("ACTE", ["PK id", "UK code", "libelle", "prix_unitaire", "actif"], 650, 430, 220)
    e_la = entity("LIGNE_ACTE", ["PK id", "FK consultation_id", "FK acte_id", "dent_fdi", "quantite", "prix_unitaire"], 980, 160, 230)
    e_fac = entity("FACTURE", ["PK id", "UK numero", "UK FK consultation_id", "FK patient_id", "FK emise_par_id", "montant_total", "statut"], 980, 430, 250)
    e_lf = entity("LIGNE_FACTURE", ["PK id", "FK facture_id", "designation", "quantite", "prix_unitaire", "montant_ligne"], 1320, 280, 230)
    e_pay = entity("PAIEMENT", ["PK id", "FK facture_id", "montant", "mode", "reference"], 1320, 530, 230)
    e_aud = entity("JOURNAL_AUDIT", ["PK id", "FK utilisateur_id", "action", "entite / entite_id"], 340, 470, 230)

    cf = f"endArrow=ERmany;startArrow=ERone;html=1;{LINE}strokeWidth=1.15;rounded=0;"
    cf01 = f"endArrow=ERzeroToMany;startArrow=ERone;html=1;{LINE}strokeWidth=1.15;"
    oneone = f"endArrow=ERone;startArrow=ERone;html=1;{LINE}strokeWidth=1.15;"
    m.edge(e_user, e_rdv, cf, "praticien")
    m.edge(e_pat, e_rdv, cf)
    m.edge(e_rdv, e_cons, oneone)
    m.edge(e_pat, e_cons, cf01)
    m.edge(e_user, e_cons, cf01)
    m.edge(e_cons, e_la, cf)
    m.edge(e_acte, e_la, cf01)
    m.edge(e_cons, e_fac, oneone)
    m.edge(e_pat, e_fac, cf01)
    m.edge(e_user, e_fac, cf01)
    m.edge(e_fac, e_lf, cf)
    m.edge(e_fac, e_pay, cf01)
    m.edge(e_user, e_aud, cf01)

    m.vertex(
        "Index : patient(nom,prenom), patient(telephone), rendez_vous(praticien_id, debut),\n"
        "facture(statut), facture(patient_id).\n"
        "CHECK fin > debut ; quantite ≥ 1 ; montant paiement > 0.",
        f"shape=note;whiteSpace=wrap;html=1;size=14;fillColor=#FFF8E7;strokeColor=#C4A35A;"
        f"fontColor={NAVY};align=left;spacing=8;fontSize=11;fontFamily=Calibri;",
        40, 860, 540, 110,
    )
    return m


def main():
    pages = [use_case_page(), class_page(), seq_page_rdv(), seq_page_facture(), er_page()]
    xml = (
        '<?xml version="1.0" encoding="UTF-8"?>\n'
        '<mxfile host="app.diagrams.net" agent="DentalSoft-spec" version="22.1.0" type="device">'
        + "".join(p.xml() for p in pages)
        + "</mxfile>\n"
    )
    OUT.write_text(xml, encoding="utf-8")
    print(OUT)


if __name__ == "__main__":
    main()
