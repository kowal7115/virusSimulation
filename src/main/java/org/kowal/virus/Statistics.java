package org.kowal.virus;

import java.util.List;

public class Statistics {
    private int totalInfected;
    private int totalDeaths;
    private int totalRecovered;

    public int getTotalInfected() {
        return this.totalInfected;
    }

    public void update(List<Region> regions) {
        totalInfected = 0;
        totalDeaths = 0;
        totalRecovered = 0;

        for (Region region : regions) {
            totalInfected += region.getPopulation().get(PopulationStatus.INFECTED);
            totalDeaths += region.getPopulation().get(PopulationStatus.DEAD);
            totalRecovered += region.getPopulation().get(PopulationStatus.RECOVERED);
        }
    }

    public String generateReport() {
        return String.format(
                "Statystyki globalne:\n" +
                        "  Zarażeni   : %d\n" +
                        "  Zgony      : %d\n" +
                        "  Wyleczeni  : %d\n",
                totalInfected,
                totalDeaths,
                totalRecovered
        );
    }




}

