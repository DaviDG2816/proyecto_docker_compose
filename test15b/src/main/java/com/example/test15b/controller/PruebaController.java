package com.example.test15b.controller;

import com.example.test15b.model.Prueba;
import com.example.test15b.repository.PruebaRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class PruebaController {

    private final PruebaRepository pruebaRepository;

    public PruebaController(PruebaRepository pruebaRepository) {
        this.pruebaRepository = pruebaRepository;
    }

    /**
     * GET /saludar -> saludo. (En el taller se "modifica el de saludo" para probar CI/CD.)
     */
    @GetMapping("/saludar")
    public String saludar() {
        return "Hola mundo desde test15b";
    }

    /**
     * GET /sumar?numero1=5&numero2=7 -> suma de los dos numeros.
     */
    @GetMapping("/sumar")
    public int sumar(@RequestParam int numero1, @RequestParam int numero2) {
        return numero1 + numero2;
    }

    /**
     * GET /lista -> todos los registros de la tabla `prueba`.
     */
    @GetMapping("/lista")
    public List<Prueba> lista() {
        return pruebaRepository.findAll();
    }

    /**
     * GET /ping -> endpoint simple para probar CI / CD ("Prueba funciona CD").
     */
    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    /**
     * GET /test_cd -> endpoint de prueba final de Continuous Deployment.
     */
    @GetMapping("/test_cd")
    public String cd() {
        return "Hola desde CD";
    }
}
