package pe.gob.minsa.sivel.netlab.integration.service;

import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FhirValidationService {

    @Autowired
    private IGenericClient fhirClient;

    /**
     * Valida un recurso FHIR contra un perfil específico
     */
    public OperationOutcome validateResource(Resource resource, String profileUrl) {
        try {
            // Crear parámetros para la operación $validate
            Parameters parameters = new Parameters();
            
            // Agregar el recurso a validar
            parameters.addParameter()
                .setName("resource")
                .setResource(resource);
            
            // Agregar el perfil contra el cual validar
            if (profileUrl != null) {
                parameters.addParameter()
                    .setName("profile")
                    .setValue(new StringType(profileUrl));
            }

            // Ejecutar validación
            return fhirClient.operation()
                .onType(resource.getClass())
                .named("$validate")
                .withParameters(parameters)
                .returnResourceType(OperationOutcome.class)
                .execute();
            
        } catch (Exception e) {
            // Crear un OperationOutcome de error si falla la validación
            OperationOutcome outcome = new OperationOutcome();
            outcome.addIssue()
                .setSeverity(OperationOutcome.IssueSeverity.ERROR)
                .setCode(OperationOutcome.IssueType.EXCEPTION)
                .setDiagnostics("Error durante la validación: " + e.getMessage());
            return outcome;
        }
    }

    /**
     * Verifica si el resultado de validación es exitoso
     */
    public boolean isValid(OperationOutcome outcome) {
        if (outcome == null || !outcome.hasIssue()) {
            return true;
        }
        
        // Considerar válido si no hay errores fatales
        return outcome.getIssue().stream()
            .noneMatch(issue -> 
                issue.getSeverity() == OperationOutcome.IssueSeverity.ERROR ||
                issue.getSeverity() == OperationOutcome.IssueSeverity.FATAL
            );
    }

    /**
     * Obtiene mensajes de error de validación
     */
    public List<String> getValidationErrors(OperationOutcome outcome) {
        if (outcome == null || !outcome.hasIssue()) {
            return List.of();
        }
        
        return outcome.getIssue().stream()
            .filter(issue -> 
                issue.getSeverity() == OperationOutcome.IssueSeverity.ERROR ||
                issue.getSeverity() == OperationOutcome.IssueSeverity.FATAL
            )
            .map(issue -> 
                String.format("%s: %s", 
                    issue.getCode() != null ? issue.getCode().getDisplay() : "Error",
                    issue.getDiagnostics() != null ? issue.getDiagnostics() : "Sin detalles")
            )
            .collect(Collectors.toList());
    }

    /**
     * Valida un Patient contra el perfil peruano
     */
    public OperationOutcome validatePatient(Patient patient) {
        return validateResource(patient, "https://minsa.gob.pe/fhir/StructureDefinition/PacientePe");
    }

    /**
     * Valida una Observation contra el perfil peruano
     */
    public OperationOutcome validateObservation(Observation observation) {
        return validateResource(observation, "https://minsa.gob.pe/fhir/StructureDefinition/ObservacionLaboratorioPe");
    }
}