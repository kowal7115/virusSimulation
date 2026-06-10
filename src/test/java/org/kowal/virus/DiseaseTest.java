package org.kowal.virus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DiseaseTest {

    private Region region;
    private Disease disease;

    @BeforeEach
    void setUp() {
        // Creating a new region befor every test
        region = new Region(0, 0, 1000, Climate.TEMPERATE, 0.5f, 0.8f);
        disease = new Disease();
    }

    // Test 1: no infected = calculateInfections does nothing
    @Test
    void testNoInfectionsWhenNoInfected() {
        region.setDisease(disease);
        // 0 infected at the start
        assertEquals(0, region.getPopulation().get(PopulationStatus.INFECTED));

        region.calculateInfections();

        assertEquals(0, region.getPopulation().get(PopulationStatus.INFECTED));
        assertEquals(1000, region.getPopulation().get(PopulationStatus.HEALTHY));
    }

    // Test 2: no disease = claculateInfections does nothing
    @Test
    void testNoInfectionsWhenNoDiseaseSet() {
        region.getPopulation().put(PopulationStatus.INFECTED, 50);
        region.getPopulation().put(PopulationStatus.HEALTHY, 950);

        region.calculateInfections(); //should exit at the start

        assertEquals(50, region.getPopulation().get(PopulationStatus.INFECTED));
    }

    // Test 3: Infection is spreading
    @Test
    void testInfectionSpreads() {
        region.setDisease(disease);
        region.getPopulation().put(PopulationStatus.INFECTED, 200);
        region.getPopulation().put(PopulationStatus.HEALTHY, 800);

        region.calculateInfections();

        // after a turn there should be more infected then before
        int infected = region.getPopulation().get(PopulationStatus.INFECTED);
        assertTrue(region.getPopulation().get(PopulationStatus.HEALTHY) <= 800);
    }

    // Test 4: updatePopulation — infected turned in to healthy or dead
    @Test
    void testUpdatePopulationReducesInfected() {
        region.setDisease(disease);
        region.getPopulation().put(PopulationStatus.INFECTED, 500);
        region.getPopulation().put(PopulationStatus.HEALTHY, 500);

        region.updatePopulation();

        int infected = region.getPopulation().get(PopulationStatus.INFECTED);
        int recovered = region.getPopulation().get(PopulationStatus.RECOVERED);
        int dead = region.getPopulation().get(PopulationStatus.DEAD);

        assertEquals(1000, region.getPopulation().values().stream().mapToInt(Integer::intValue).sum());
        assertTrue(region.getPopulation().get(PopulationStatus.INFECTED) <= 500);
    }

    // Test 5: Lockdown lowers infection rate (statistic test)
    @Test
    void testLockdownActivatesWhenInfectionRateHigh() {

        region.getPopulation().put(PopulationStatus.INFECTED, 400);
        region.getPopulation().put(PopulationStatus.HEALTHY, 600);

        region.getPolicyStatus().updatePolicy(region);

        assertTrue(region.getPolicyStatus().isLockdown());
    }

}