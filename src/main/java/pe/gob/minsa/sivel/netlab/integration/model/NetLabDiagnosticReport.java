package pe.gob.minsa.sivel.netlab.integration.model;

import java.util.List;

public class NetLabDiagnosticReport {
    private String reportId;
    private String pacienteId;
    private String reportDate;
    private String status;
    private List<String> testIds; // IDs de las pruebas incluidas en el reporte
    private String conclusion;
    private String diagnostico;

    public NetLabDiagnosticReport() {}

    public NetLabDiagnosticReport(String reportId, String pacienteId, List<String> testIds) {
        this.reportId = reportId;
        this.pacienteId = pacienteId;
        this.testIds = testIds;
        this.status = "FINAL";
    }

    // Getters y Setters
    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }

    public String getPacienteId() { return pacienteId; }
    public void setPacienteId(String pacienteId) { this.pacienteId = pacienteId; }

    public String getReportDate() { return reportDate; }
    public void setReportDate(String reportDate) { this.reportDate = reportDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<String> getTestIds() { return testIds; }
    public void setTestIds(List<String> testIds) { this.testIds = testIds; }

    public String getConclusion() { return conclusion; }
    public void setConclusion(String conclusion) { this.conclusion = conclusion; }

    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }
}