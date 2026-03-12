package org.example.ex02.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public class PowerPants {

    @JsonProperty("power_plants")
    private Map<String, PowerPlant> powerPlants;

    public Map<String, PowerPlant> getPowerPlants() {
        return powerPlants;
    }

    public void setPowerPlants(Map<String, PowerPlant> powerPlants) {
        this.powerPlants = powerPlants;
    }
}
