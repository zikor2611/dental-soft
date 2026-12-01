package ma.dentalPro.cabinet.dto;

import java.util.List;

public record TablePage(List<String> columns, List<List<String>> rows) {}
