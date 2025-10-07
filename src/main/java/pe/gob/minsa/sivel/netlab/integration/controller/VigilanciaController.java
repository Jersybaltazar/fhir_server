package pe.gob.minsa.sivel.netlab.integration.controller;

import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/vigilancia")
public class VigilanciaController {

    @Autowired
    private IGenericClient fhirClient;

    // Endpoint 1: Casos confirmados de dengue
    @GetMapping("/dengue/confirmados")
    public Map<String, Object> getCasosDengueConfirmados() {
        Map<String, Object> resultado = new HashMap<>();
        
        try {
            // Buscar todas las observaciones de dengue IgG positivo
            Bundle bundle = fhirClient.search()
                .forResource(Observation.class)
                .where(Observation.CODE.exactly().code("94500-6"))
                .and(Observation.VALUE_STRING.contains().value("POSITIVO"))
                .returnBundle(Bundle.class)
                .execute();

            resultado.put("totalCasos", bundle.getTotal());
            resultado.put("casos", bundle.getEntry());
            resultado.put("estado", "success");
            
        } catch (Exception e) {
            resultado.put("estado", "error");
            resultado.put("mensaje", e.getMessage());
        }
        
        return resultado;
    }

    // Endpoint 2: Resumen epidemiológico
    @GetMapping("/resumen")
    public Map<String, Object> getResumenEpidemiologico() {
        Map<String, Object> resumen = new HashMap<>();
        
        try {
            // Casos confirmados IgG
            Bundle dengueIgG = fhirClient.search()
                .forResource(Observation.class)
                .where(Observation.CODE.exactly().code("94500-6"))
                .and(Observation.VALUE_STRING.contains().value("POSITIVO"))
                .returnBundle(Bundle.class)
                .execute();

            // Casos NS1 positivo
            Bundle dengueNS1 = fhirClient.search()
                .forResource(Observation.class)
                .where(Observation.CODE.exactly().code("68949-9"))
                .and(Observation.VALUE_STRING.contains().value("POSITIVO"))
                .returnBundle(Bundle.class)
                .execute();

            // Total pacientes
            Bundle pacientes = fhirClient.search()
                .forResource(Patient.class)
                .returnBundle(Bundle.class)
                .execute();

            resumen.put("casosDengueIgG", dengueIgG.getTotal());
            resumen.put("casosDengueNS1", dengueNS1.getTotal());
            resumen.put("totalPacientes", pacientes.getTotal());
            resumen.put("tasaPositividad", dengueIgG.getTotal() > 0 ? 
                (double) dengueIgG.getTotal() / pacientes.getTotal() * 100 : 0);
            resumen.put("estado", "success");
            
        } catch (Exception e) {
            resumen.put("estado", "error");
            resumen.put("mensaje", e.getMessage());
        }
        
        return resumen;
    }

    // Endpoint 3: Búsqueda por fecha
    @GetMapping("/dengue/por-fecha")
    public Map<String, Object> getCasosPorFecha(
            @RequestParam String fechaDesde,
            @RequestParam String fechaHasta) {
        Map<String, Object> resultado = new HashMap<>();
        
        try {
            Bundle bundle = fhirClient.search()
                .forResource(Observation.class)
                .where(Observation.CODE.exactly().code("94500-6"))
                .and(Observation.VALUE_STRING.contains().value("POSITIVO"))
                .and(Observation.DATE.afterOrEquals().day(fechaDesde))
                .and(Observation.DATE.beforeOrEquals().day(fechaHasta))
                .returnBundle(Bundle.class)
                .execute();

            resultado.put("totalCasos", bundle.getTotal());
            resultado.put("fechaDesde", fechaDesde);
            resultado.put("fechaHasta", fechaHasta);
            resultado.put("casos", bundle.getEntry());
            resultado.put("estado", "success");
            
        } catch (Exception e) {
            resultado.put("estado", "error");
            resultado.put("mensaje", e.getMessage());
        }
        
        return resultado;
    }
}