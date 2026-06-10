package com.example.routing.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Collections;
import java.util.List;

/**
 * Minimal projection of a single entry in the mledoze/countries dataset.
 * Only the fields required for land routing are mapped; everything else is ignored.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Country {

    private String cca3;
    private List<String> borders;

    public String getCca3() {
        return cca3;
    }

    public void setCca3(String cca3) {
        this.cca3 = cca3;
    }

    public List<String> getBorders() {
        return borders == null ? Collections.emptyList() : borders;
    }

    public void setBorders(List<String> borders) {
        this.borders = borders;
    }
}
