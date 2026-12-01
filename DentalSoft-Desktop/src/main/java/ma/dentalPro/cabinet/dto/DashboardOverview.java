package ma.dentalPro.cabinet.dto;

/** Synthèse de période et file d'attente actuelle, lues dans la même transaction. */
public record DashboardOverview(TablePage metrics, TablePage appointments, TablePage waiting) {}
