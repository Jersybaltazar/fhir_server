package pe.gob.minsa.sivel.netlab.integration.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NetLabTestResult {
    private String testId;
    private String pacienteId;
    private String testCode;      // Código LOINC: "4548-4" para Hemoglobina
    private String testName;      // Nombre: "Hemoglobina"
    private String value;         // Valor: "14.2"
    private String unit;          // Unidad: "g/dL"
    private String resultDate;    // Fecha del resultado
    private String status;        // "FINAL", "PRELIMINARY"
    private String interpretation; // "NORMAL", "ALTO", "BAJO"
    private String referenceRange; // "12.0-16.0 g/dL"

    // Constructor vacío
    public NetLabTestResult() {
        this.resultDate = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        this.status = "FINAL";
    }

    // Constructor completo
    public NetLabTestResult(String testId, String pacienteId, String testCode, 
                           String testName, String value, String unit) {
        this();
        this.testId = testId;
        this.pacienteId = pacienteId;
        this.testCode = testCode;
        this.testName = testName;
        this.value = value;
        this.unit = unit;
    }

    // Getters y Setters
    public String getTestId() { return testId; }
    public void setTestId(String testId) { this.testId = testId; }

    public String getPacienteId() { return pacienteId; }
    public void setPacienteId(String pacienteId) { this.pacienteId = pacienteId; }

    public String getTestCode() { return testCode; }
    public void setTestCode(String testCode) { this.testCode = testCode; }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getResultDate() { return resultDate; }
    public void setResultDate(String resultDate) { this.resultDate = resultDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getInterpretation() { return interpretation; }
    public void setInterpretation(String interpretation) { this.interpretation = interpretation; }

    public String getReferenceRange() { return referenceRange; }
    public void setReferenceRange(String referenceRange) { this.referenceRange = referenceRange; }

    @Override
    public String toString() {
        return "NetLabTestResult{" +
                "testId='" + testId + '\'' +
                ", pacienteId='" + pacienteId + '\'' +
                ", testCode='" + testCode + '\'' +
                ", testName='" + testName + '\'' +
                ", value='" + value + '\'' +
                ", unit='" + unit + '\'' +
                '}';
    }
}