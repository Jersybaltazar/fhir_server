package pe.gob.minsa.sivel.netlab.integration.service;

import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.gob.minsa.sivel.netlab.integration.model.NetLabPatient;
import pe.gob.minsa.sivel.netlab.integration.model.NetLabTestResult;
import pe.gob.minsa.sivel.netlab.integration.model.NetLabDiagnosticReport;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class FhirTransformerService {

    @Autowired
    private IGenericClient fhirClient;

    @Autowired
    private FhirValidationService validationService;

    // Método existente para Patient
    public Patient transformToFhirPatient(NetLabPatient netlabPatient) {
        Patient patient = new Patient();
        
        // Metadata y perfil peruano
        patient.getMeta().addProfile("https://minsa.gob.pe/fhir/StructureDefinition/PacientePe");
        
        // Identificador con DNI según estándar peruano
        patient.addIdentifier()
            .setSystem("http://www.reniec.gob.pe/dni")
            .setValue(netlabPatient.getDni());
        
        // Nombre del paciente
        patient.addName()
            .setFamily(netlabPatient.getApellidos())
            .addGiven(netlabPatient.getNombres());
        
        // Género si está disponible
        if (netlabPatient.getGenero() != null) {
            patient.setGender(Enumerations.AdministrativeGender.fromCode(netlabPatient.getGenero()));
        }
        
        // Fecha de nacimiento si está disponible
        if (netlabPatient.getFechaNacimiento() != null) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date fechaNacimiento = sdf.parse(netlabPatient.getFechaNacimiento());
                patient.setBirthDate(fechaNacimiento);
            } catch (ParseException e) {
                // Si no se puede parsear la fecha, log el error pero continúa
                System.err.println("Error parsing birth date: " + netlabPatient.getFechaNacimiento());
            }
        }
        
        // Establecer ID personalizado basado en el ID de NetLab
        patient.setId("netlab-" + netlabPatient.getPacienteId());
        
        return patient;
    }

    // Nuevo método para Observation
    public Observation transformToFhirObservation(NetLabTestResult netlabResult) {
        Observation observation = new Observation();
        
        // Metadata y perfil peruano
        observation.getMeta().addProfile("https://minsa.gob.pe/fhir/StructureDefinition/ObservacionLaboratorioPe");
        observation.setStatus(Observation.ObservationStatus.FINAL);
        
        // Categoría de laboratorio
        observation.addCategory()
            .addCoding()
            .setSystem("http://terminology.hl7.org/CodeSystem/observation-category")
            .setCode("laboratory")
            .setDisplay("Laboratory");
        
        // Código de la prueba (LOINC)
        observation.getCode().addCoding()
            .setSystem("http://loinc.org")
            .setCode(netlabResult.getTestCode())
            .setDisplay(netlabResult.getTestName());
        
        // Referencia al paciente
        observation.setSubject(new Reference("Patient/" + netlabResult.getPacienteId()));
        
        // Valor de la observación
        setObservationValue(observation, netlabResult);
        
        // Fecha del resultado
        if (netlabResult.getResultDate() != null) {
            observation.setEffective(new DateTimeType(netlabResult.getResultDate()));
        } else {
            observation.setEffective(new DateTimeType(new Date()));
        }
        
        // Interpretación si está disponible
        if (netlabResult.getInterpretation() != null) {
            setInterpretation(observation, netlabResult.getInterpretation());
        }
        
        // Rango de referencia si está disponible
        if (netlabResult.getReferenceRange() != null) {
            setReferenceRange(observation, netlabResult.getReferenceRange());
        }
        
        // ID único para la observación
        observation.setId("obs-" + (netlabResult.getTestId() != null ? netlabResult.getTestId() : UUID.randomUUID().toString()));
        
        return observation;
    }

    // Nuevo método para DiagnosticReport
    public DiagnosticReport transformToFhirDiagnosticReport(NetLabDiagnosticReport netlabReport, List<Observation> observations) {
        DiagnosticReport report = new DiagnosticReport();
        
        report.setStatus(DiagnosticReport.DiagnosticReportStatus.FINAL);
        
        // Código del reporte
        report.getCode().addCoding()
            .setSystem("http://loinc.org")
            .setCode("11502-2")
            .setDisplay("Laboratory report");
        
        // Referencia al paciente
        report.setSubject(new Reference("Patient/netlab-" + netlabReport.getPacienteId()));
        
        // Fecha del reporte
        if (netlabReport.getReportDate() != null) {
            report.setEffective(new DateTimeType(netlabReport.getReportDate()));
        } else {
            report.setIssuedElement(new InstantType(new Date()));
        }
        
        // Agregar referencias a las observaciones
        for (Observation observation : observations) {
            report.addResult(new Reference(observation.getId()));
        }
        
        // Conclusión si está disponible
        if (netlabReport.getConclusion() != null) {
            report.setConclusion(netlabReport.getConclusion());
        }
        
        // Diagnóstico si está disponible
        if (netlabReport.getDiagnostico() != null) {
            report.addConclusionCode()
                .setText(netlabReport.getDiagnostico());
        }
        
        report.setId("dr-" + (netlabReport.getReportId() != null ? netlabReport.getReportId() : UUID.randomUUID().toString()));
        
        return report;
    }

    // Métodos auxiliares privados
    private void setObservationValue(Observation observation, NetLabTestResult netlabResult) {
        if (netlabResult.getUnit() != null && !netlabResult.getUnit().isEmpty()) {
            try {
                // Intentar parsear como número
                double numericValue = Double.parseDouble(netlabResult.getValue());
                observation.setValue(new Quantity()
                    .setValue(numericValue)
                    .setUnit(netlabResult.getUnit())
                    .setSystem("http://unitsofmeasure.org"));
            } catch (NumberFormatException e) {
                // Si no es numérico, usar string
                observation.setValue(new StringType(netlabResult.getValue()));
            }
        } else {
            observation.setValue(new StringType(netlabResult.getValue()));
        }
    }

    private void setInterpretation(Observation observation, String interpretation) {
        CodeableConcept interpretationConcept = new CodeableConcept();
        
        // Mapeo simple de interpretaciones
        String system = "http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation";
        String code = "N";
        String display = "Normal";
        
        switch (interpretation.toUpperCase()) {
            case "ALTO":
            case "HIGH":
                code = "H";
                display = "High";
                break;
            case "BAJO":
            case "LOW":
                code = "L";
                display = "Low";
                break;
            case "CRITICO":
            case "CRITICAL":
                code = "CRIT";
                display = "Critical";
                break;
        }
        
        interpretationConcept.addCoding()
            .setSystem(system)
            .setCode(code)
            .setDisplay(display);
        
        observation.addInterpretation(interpretationConcept);
    }

    private void setReferenceRange(Observation observation, String referenceRange) {
        Observation.ObservationReferenceRangeComponent range = observation.addReferenceRange();
        
        // Parseo simple del rango de referencia (formato: "12.0-16.0 g/dL")
        if (referenceRange.contains("-")) {
            String[] parts = referenceRange.split("-");
            if (parts.length == 2) {
                try {
                    String lowStr = parts[0].replaceAll("[^0-9.]", "").trim();
                    String highStr = parts[1].replaceAll("[^0-9.]", "").trim();
                    
                    range.setLow(new Quantity().setValue(Double.parseDouble(lowStr)));
                    range.setHigh(new Quantity().setValue(Double.parseDouble(highStr)));
                    
                    // Extraer unidad si está presente
                    if (referenceRange.contains(" ")) {
                        String unit = referenceRange.substring(referenceRange.lastIndexOf(" ") + 1);
                        range.getLow().setUnit(unit);
                        range.getHigh().setUnit(unit);
                    }
                } catch (NumberFormatException e) {
                    range.setText(referenceRange);
                }
            }
        } else {
            range.setText(referenceRange);
        }
    }

    // Métodos de creación en el servidor FHIR (existentes y nuevos)
    public String createPatientInFhirServer(Patient patient) {
        try {
            // Validar antes de crear
            //OperationOutcome validation = validationService.validatePatient(patient);
            //if (!validationService.isValid(validation)) {
            //    return "Paciente no válido: " + String.join(", ", validationService.getValidationErrors(validation));
            //}
            
            var outcome = fhirClient.create()
                .resource(patient)
                .execute();
            return "Paciente creado con ID: " + outcome.getId().getIdPart();
        } catch (Exception e) {
            return "Error al crear paciente: " + e.getMessage();
        }
    }

    public String createObservationInFhirServer(Observation observation) {
        try {
            // Validar antes de crear
            //OperationOutcome validation = validationService.validateObservation(observation);
            //if (!validationService.isValid(validation)) {
            //    return "Observación no válida: " + String.join(", ", validationService.getValidationErrors(validation));
            //}

            var outcome = fhirClient.create()
                .resource(observation)
                .execute();
            return "Observación creada con ID: " + outcome.getId().getIdPart();
        } catch (Exception e) {
            return "Error al crear observación: " + e.getMessage();
        }
    }

    public String createDiagnosticReportInFhirServer(DiagnosticReport report) {
        try {
            var outcome = fhirClient.create()
                .resource(report)
                .execute();
            return "DiagnosticReport creado con ID: " + outcome.getId().getIdPart();
        } catch (Exception e) {
            return "Error al crear diagnostic report: " + e.getMessage();
        }
    }
}