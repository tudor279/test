package org.example.rest.dto;

public class ConfigurationRequest {

    private int n;
    private String values;

    public ConfigurationRequest() {
    }

    public int getN() {
        return n;
    }

    public void setN(int n) {
        this.n = n;
    }

    public String getValues() {
        return values;
    }

    public void setValues(String values) {
        this.values = values;
    }
}
