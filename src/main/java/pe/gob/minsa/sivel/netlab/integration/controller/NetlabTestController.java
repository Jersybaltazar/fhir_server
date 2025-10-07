package pe.gob.minsa.sivel.netlab.integration.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController // Marca esta clase como un controlador REST
@RequestMapping("/api/netlab") // Prefijo de la ruta para todos los endpoints de este controlador
public class NetlabTestController {

    @GetMapping("/test") // Mapea las solicitudes GET a "/api/netlab/test"
    public String testEndpoint() {
        return "¡El servicio netlab-integration está funcionando!";
    }
}