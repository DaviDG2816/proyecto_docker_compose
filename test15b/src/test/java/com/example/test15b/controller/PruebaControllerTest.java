package com.example.test15b.controller;

import com.example.test15b.model.Prueba;
import com.example.test15b.repository.PruebaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PruebaController.class)
class PruebaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PruebaRepository pruebaRepository;

    @Test
    void saludarDevuelveSaludo() throws Exception {
        mockMvc.perform(get("/saludar"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hola mundo desde test15b"));
    }

    @Test
    void sumarSumaDosNumeros() throws Exception {
        mockMvc.perform(get("/sumar").param("numero1", "5").param("numero2", "7"))
                .andExpect(status().isOk())
                .andExpect(content().string("12"));
    }

    @Test
    void listaDevuelveRegistros() throws Exception {
        when(pruebaRepository.findAll()).thenReturn(List.of(
                new Prueba(1, "test1"),
                new Prueba(2, "test2")
        ));

        mockMvc.perform(get("/lista"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].pru_id").value(1))
                .andExpect(jsonPath("$[0].pru_desc").value("test1"))
                .andExpect(jsonPath("$[1].pru_id").value(2))
                .andExpect(jsonPath("$[1].pru_desc").value("test2"));
    }

    @Test
    void pingDevuelvePong() throws Exception {
        mockMvc.perform(get("/ping"))
                .andExpect(status().isOk())
                .andExpect(content().string("pong"));
    }
}
