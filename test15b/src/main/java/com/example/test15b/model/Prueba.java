package com.example.test15b.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "prueba")
public class Prueba {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pru_id")
    private Integer pru_id;

    @Column(name = "pru_desc", nullable = false, length = 100)
    private String pru_desc;

    public Prueba() {
    }

    public Prueba(Integer pru_id, String pru_desc) {
        this.pru_id = pru_id;
        this.pru_desc = pru_desc;
    }

    public Integer getPru_id() {
        return pru_id;
    }

    public void setPru_id(Integer pru_id) {
        this.pru_id = pru_id;
    }

    public String getPru_desc() {
        return pru_desc;
    }

    public void setPru_desc(String pru_desc) {
        this.pru_desc = pru_desc;
    }
}
