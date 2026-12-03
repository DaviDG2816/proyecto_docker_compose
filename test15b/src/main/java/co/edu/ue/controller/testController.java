package co.edu.ue.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import co.edu.ue.entities.Prueba;
import co.edu.ue.service.IPruebaService;

@RestController
@CrossOrigin(origins = "*")
public class testController {

	@Autowired
	IPruebaService services;

	@GetMapping("/test_cd")
	public String cd() {
		return "Hola desde CD";
	}

	@GetMapping(value = "/saludar")
	public String hello(@RequestParam(defaultValue = "") String nombre) {
		return "hola" + nombre;
	}

	@GetMapping(value = "/saludo")
	public String saludo() {
		return "Esto es un parcial";
	}

	@GetMapping(value = "/formalizar")
	public String hello2() {
		return "Hola estudiantes de la 16A";
	}

	@GetMapping(value = "/parimpar")
	public String EdadParOimpar(@RequestParam int numero) {
		if (numero % 2 == 0) {
			return "numero par";
		} else {
			return "numero impar";
		}
	}

	@GetMapping(value = "/parimpar")
	public String parImpar(@RequestParam int numero) {
		if (numero % 2 == 0) {
			return "numero par";
		} else {
			return "numero impar";
		}
	}

	@GetMapping(value = "/sumar")
	public int sumar(
			@RequestParam int numero1,
			@RequestParam int numero2,
			@RequestParam int numero3) {
		return numero1 + numero2 + numero3;
	}

	@GetMapping(value = "/lista")
	public List<Prueba> getTesting() {
		return services.listPrueba();
	}

}
