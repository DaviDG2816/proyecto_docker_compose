package co.edu.ue.controller;

import co.edu.ue.entities.Prueba;
import co.edu.ue.service.IPruebaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TestControllerTest {

	private MockMvc mockMvc;

	@Mock
	private IPruebaService pruebaService;

	@InjectMocks
	private testController controller;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
	}

	@Test
	void cdDevuelveHolaDesdeCd() throws Exception {
		mockMvc.perform(get("/test_cd"))
				.andExpect(status().isOk())
				.andExpect(content().string("Hola desde CD"));
	}

	@Test
	void saludarDevuelveHolaConNombre() throws Exception {
		mockMvc.perform(get("/saludar").param("nombre", "Juan"))
				.andExpect(status().isOk())
				.andExpect(content().string("holaJuan"));
	}

	@Test
	void saludoDevuelveTextoParcial() throws Exception {
		mockMvc.perform(get("/saludo"))
				.andExpect(status().isOk())
				.andExpect(content().string("Esto es un parcial"));
	}

	@Test
	void formalizarDevuelveSaludo16A() throws Exception {
		mockMvc.perform(get("/formalizar"))
				.andExpect(status().isOk())
				.andExpect(content().string("Hola estudiantes de la 16A"));
	}

	@Test
	void parImparClasificaCorrectamente() throws Exception {
		mockMvc.perform(get("/parimpar").param("numero", "4"))
				.andExpect(status().isOk())
				.andExpect(content().string("numero par"));

		mockMvc.perform(get("/parimpar").param("numero", "7"))
				.andExpect(status().isOk())
				.andExpect(content().string("numero impar"));
	}

	@Test
	void sumarSumaTresNumeros() throws Exception {
		mockMvc.perform(get("/sumar")
				.param("numero1", "5")
				.param("numero2", "7")
				.param("numero3", "3"))
				.andExpect(status().isOk())
				.andExpect(content().string("15"));
	}

	@Test
	void listaDevuelveRegistros() throws Exception {
		Prueba p1 = new Prueba();
		p1.setPruId(1);
		p1.setPruDesc("test1");
		Prueba p2 = new Prueba();
		p2.setPruId(2);
		p2.setPruDesc("test2");

		when(pruebaService.listPrueba()).thenReturn(List.of(p1, p2));

		mockMvc.perform(get("/lista"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].pruId").value(1))
				.andExpect(jsonPath("$[0].pruDesc").value("test1"))
				.andExpect(jsonPath("$[1].pruId").value(2))
				.andExpect(jsonPath("$[1].pruDesc").value("test2"));
	}
}
