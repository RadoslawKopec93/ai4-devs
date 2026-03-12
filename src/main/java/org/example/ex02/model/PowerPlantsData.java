package org.example.ex02.model;

import java.util.Map;

public class PowerPlantsData {
    private Map<String, PowerPlant> powerPlants;

    public Map<String, PowerPlant> getPowerPlants() {
        return powerPlants;
    }

    public void setPowerPlants(Map<String, PowerPlant> powerPlants) {
        this.powerPlants = powerPlants;
    }
}
