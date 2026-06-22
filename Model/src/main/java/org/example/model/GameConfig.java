package org.example.model;

import jakarta.persistence.*;

@Entity
@Table(name = "game_configs")
public class GameConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int n;

    @Column(name = "values_text", nullable = false, length = 1000)
    private String valuesText;

    public GameConfig() {
    }

    public GameConfig(int n, String valuesText) {
        this.n = n;
        this.valuesText = valuesText;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getN() {
        return n;
    }

    public void setN(int n) {
        this.n = n;
    }

    public String getValuesText() {
        return valuesText;
    }

    public void setValuesText(String valuesText) {
        this.valuesText = valuesText;
    }
}
