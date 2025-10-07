package pe.gob.minsa.sivel.netlab.integration.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pe.gob.minsa.sivel.netlab.integration.model.NetLabPatient;
import pe.gob.minsa.sivel.netlab.integration.model.NetLabTestResult;
import pe.gob.minsa.sivel.netlab.integration.model.NetLabDiagnosticReport;
import pe.gob.minsa.sivel.netlab.integration.service.FhirTransformerService;
import org.hl7.fhir.r4.model.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/transform")
public class TransformationController {

    @Autowired
    private FhirTransformerService transformerService;

    // Endpoint existente para Patient
    @PostMapping("/patient")
    public String transformPatient(@RequestBody NetLabPatient netlabPatient) {
        try {
            // Transformar NetLab → FHIR
            Patient fhirPatient = transformerService.transformToFhirPatient(netlabPatient);
            
            // Enviar al servidor FHIR
            return transformerService.createPatientInFhirServer(fhirPatient);
        } catch (Exception e) {
            return "Error en transformación: " + e.getMessage();
        }
    }

    // Nuevo endpoint para Observation
    @PostMapping("/observation")
    public String transformObservation(@RequestBody NetLabTestResult netlabResult) {
        try {
            Observation observation = transformerService.transformToFhirObservation(netlabResult);
            return transformerService.createObservationInFhirServer(observation);
        } catch (Exception e) {
            return "Error en transformación: " + e.getMessage();
        }
    }

    // Nuevo endpoint para DiagnosticReport
    @PostMapping("/diagnosticreport")
    public String transformDiagnosticReport(@RequestBody NetLabDiagnosticReport netlabReport) {
        try {
            // Para un reporte diagnóstico, necesitamos crear primero las observaciones
            // En un escenario real, esto se manejaría de forma más sofisticada
            DiagnosticReport report = transformerService.transformToFhirDiagnosticReport(netlabReport, List.of());
            return transformerService.createDiagnosticReportInFhirServer(report);
        } catch (Exception e) {
            return "Error en transformación: " + e.getMessage();
        }
    }

    // Endpoint para transformación batch (múltiples observaciones)
    @PostMapping("/observations/batch")
    public List<String> transformObservationsBatch(@RequestBody List<NetLabTestResult> netlabResults) {
        return netlabResults.stream()
            .map(this::transformObservation)
            .toList();
    }

    // Endpoint de prueba para validar conexión FHIR
    @GetMapping("/test-fhir-connection")
    public String testFhirConnection() {
        try {
            // Crear un paciente de prueba
            NetLabPatient testPatient = new NetLabPatient("TEST001", "70123456", "Test", "Usuario");
            Patient fhirPatient = transformerService.transformToFhirPatient(testPatient);
            
            return transformerService.createPatientInFhirServer(fhirPatient);
        } catch (Exception e) {
            return "Error conectando con FHIR: " + e.getMessage();
        }
    }

    // Endpoint para obtener ejemplos de datos de prueba
    @GetMapping("/examples")
    public Object getExamples() {
        return new Object() {
            public final Object patientExample = new NetLabPatient("PAT001", "70123456", "Juan", "Gomez");
            public final Object observationExample = new NetLabTestResult("HEMO001", "PAT001", "4548-4", "Hemoglobina", "14.2", "g/dL");
            public final Object diagnosticReportExample = new NetLabDiagnosticReport("REP001", "PAT001", Arrays.asList("HEMO001", "GLUC001"));
        };
    }
}