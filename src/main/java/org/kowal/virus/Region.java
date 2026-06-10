package org.kowal.virus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;



public class Region {
    private int x;
    private int y;
    private Map<PopulationStatus, Integer> population;
    private Climate climate;
    private float populationDensity;
    private float healthcareLevel;
    private Map<TransportType, List<Region>> connections;
    private PolicyStatus policyStatus;
    private Disease disease;



    public Region(int x,int y,int healthypeople, Climate climate, float density, float healthcare) {
        this.x = x;
        this.y = y;
        healthcareLevel = healthcare;
        this.climate = climate;
        populationDensity = density;

        this.population = new HashMap<>();
        this.population.put(PopulationStatus.HEALTHY, healthypeople);
        this.population.put(PopulationStatus.INFECTED, 0);
        this.population.put(PopulationStatus.RECOVERED, 0);
        this.population.put(PopulationStatus.DEAD, 0);

        this.policyStatus=new PolicyStatus(false, true, false);
        this.connections = new HashMap<>();
    }

    public void setDisease(Disease disease) {
        this.disease = disease;
    }

    public PolicyStatus getPolicyStatus() {
        return policyStatus;
    }

    public int getX() { return x; }

    public int getY() { return y; }

    public Map<PopulationStatus, Integer> getPopulation() {
        return population;
    }


    private String getPolicyInlineSummary() {
        return String.format(
                "  Lockdown: %s | Granice: %s | Szczepienia: %s",
                policyStatus.isLockdown() ? "TAK" : "NIE",
                policyStatus.isBordersOpen() ? "TAK" : "NIE",
                policyStatus.isVaccinationProgram() ? "TAK" : "NIE"
        );
    }
    public String getTransportSummary() {
        StringBuilder sb = new StringBuilder("Transport: ");
        for (TransportType type : connections.keySet()) {
            sb.append(type.name()).append(" ");
        }
        return sb.toString();
    }

    public String getSummary() {
        return String.format(
                "Region (%d,%d) | Klimat: %9s | Gęstość: %.2f | Opieka: %.2f | Zdrowi: %4d | Zarażeni: %4d | Wyleczeni: %4d | Zmarli: %4d | %s | %s",
                x, y,
                climate.name(),
                populationDensity,
                healthcareLevel,
                population.get(PopulationStatus.HEALTHY),
                population.get(PopulationStatus.INFECTED),
                population.get(PopulationStatus.RECOVERED),
                population.get(PopulationStatus.DEAD),
                getPolicyInlineSummary(),
                getTransportSummary()

        );
    }


    private Random random = new Random();

    public void calculateInfections() {
        if (disease == null || population.get(PopulationStatus.INFECTED) == 0) return;

        int healthy = population.get(PopulationStatus.HEALTHY);
        int infected = population.get(PopulationStatus.INFECTED);
        int recovered = population.get(PopulationStatus.RECOVERED);
        int totalPopulation = healthy + infected + recovered;

        if (healthy == 0 || totalPopulation == 0) return;


        float baseInfectivity = disease.getInfectivity();
        float climateEffect = disease.getClimateEffect(climate);
        float densityEffect = (float) Math.sqrt(populationDensity);
        float policyModifier = policyStatus.isLockdown() ? 0.5f : 1.0f; // lockdown zmniejsza zakażenia

        // zwiekszanie infekcyjnosci za kazdy srodek transportu dostepny
        int transportTypesCount = connections.size();
        float transportEffect = 1.0f + (0.2f * transportTypesCount); // +20% na każdy typ transportu

        if (policyStatus.isVaccinationProgram()) {
            policyModifier *= 0.7f; // program szczepień dodatkowo zmniejsza infekcyjność
        }

        if (policyStatus.isBordersOpen()) {
            policyModifier *= 0.85f; // zamkniecie granic zmniejsza infekcyjnosc
        }

        float infectivity = baseInfectivity * climateEffect * densityEffect * policyModifier * transportEffect;
        float infectionChance = infectivity * infected / totalPopulation;

        int newInfections = 0;
        for (int i = 0; i < healthy; i++) {
            if (random.nextFloat() < infectionChance) {
                newInfections++;
            }
        }


        newInfections = Math.min(newInfections, healthy);
        population.put(PopulationStatus.HEALTHY, healthy - newInfections);
        population.put(PopulationStatus.INFECTED, infected + newInfections);

    }

    public void updatePopulation() {
        if (disease == null) return;

        int infected = population.get(PopulationStatus.INFECTED);
        int recovered = population.get(PopulationStatus.RECOVERED);
        int dead = population.get(PopulationStatus.DEAD);

        int newRecovered = 0;
        int newDead = 0;

        for (int i = 0; i < infected; i++) {

            float healthcareBonus = healthcareLevel * 0.6f;
            float deathChance = disease.getMortalityRate() * (1.3f - healthcareLevel);
            float recoveryChance = disease.getRecoveryRate() * (healthcareBonus+0.5f);

            if (random.nextFloat() < deathChance) {
                newDead++;
            } else if (random.nextFloat() < recoveryChance) {
                newRecovered++;
            }
        }

        infected = infected - newRecovered - newDead;
        if (infected < 0) infected = 0;

        population.put(PopulationStatus.INFECTED, infected);
        population.put(PopulationStatus.RECOVERED, recovered + newRecovered);
        population.put(PopulationStatus.DEAD, dead + newDead);

    }

    public Map<TransportType, List<Region>> getConnections() {
        return connections;
    }


    public Disease getDisease() {
        return disease;
    }


    public boolean hasTransportType(TransportType type) {
        return connections.containsKey(type);
    }
}
