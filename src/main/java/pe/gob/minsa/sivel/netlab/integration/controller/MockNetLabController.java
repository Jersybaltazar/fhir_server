package pe.gob.minsa.sivel.netlab.integration.controller;

import pe.gob.minsa.sivel.netlab.integration.model.NetLabPatient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/mock/netlab")
public class MockNetLabController {

    @GetMapping("/patients")
    public List<NetLabPatient> getMockPatients() {
        // Datos de ejemplo simulando NetLab
        return Arrays.asList(
            new NetLabPatient("PAT001", "70123456", "Juan", "Gomez"),
            new NetLabPatient("PAT002", "70234567", "Maria", "Lopez"),
            new NetLabPatient("PAT003", "70345678", "Carlos", "Rodriguez")
        );
    }
    
    @GetMapping("/test")
    public String testMock() {
        return "Mock NetLab API está funcionando!";
    }
}