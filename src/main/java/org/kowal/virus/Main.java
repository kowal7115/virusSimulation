package org.kowal.virus;

import java.util.Random;

// kolory co oznaczaja:
// 🔴 - ktos jest zarazony
// 🟢 - wszyscy sa zdrowi
// ⚫️ - 40% wszystkich mieszkancow umarlo
// ⚪ - jest wiecej wyleczonych niz zarazonych️




public class Main {
    public static void main(String[] args) {
        World world = new World();
        world.initialWorld(10, 10);

        Region[][] map = world.getRegions();

        Random rand = new Random();
        int randX = rand.nextInt(10);
        int randY = rand.nextInt(10);

        Region startRegion = map[randX][randY];
        startRegion.getPopulation().put(PopulationStatus.HEALTHY, startRegion.getPopulation().get(PopulationStatus.HEALTHY) - 30);
        startRegion.getPopulation().put(PopulationStatus.INFECTED, 30);
        System.out.printf("\n🔴 Choroba zaczyna się w regionie (%d, %d)\n", randX, randY);
        Disease disease = new Disease();
        startRegion.setDisease(disease);


        System.out.println("=== Mapa świata (10x10) ===");

        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                if (x == randX && y == randY) System.out.print(" 🔴 ");
                else System.out.print(" 🟢 ");
            }
            System.out.println();
        }

        Statistics stats = new Statistics();
        int turn = 1;
        boolean simulationActive = true;

        while (simulationActive && turn <= 100) {
            System.out.println("\n=== TURA " + turn + " ===");
            world.updateSimulation();
            stats.update(world.getAllRegions());


            System.out.println("\n=== SZCZEGÓŁY REGIONÓW ===");
            for (int y = 0; y < 10; y++) {
                for (int x = 0; x < 10; x++) {
                    System.out.println(map[x][y].getSummary());
                }
            }

            System.out.println("\n" + stats.generateReport());
            System.out.println(world.getMapStatus());


            if (stats.getTotalInfected() == 0) {
                System.out.println("\n=== KONIEC SYMULACJI ===");
                System.out.println("Choroba wygasła. Liczba zarażonych: 0");
                simulationActive = false;
            }

            turn++;
        }

        if (simulationActive) {
            System.out.println("\n=== SYMULACJA PRZERWANA ===");
            System.out.println("Osiągnięto limit 100 tur. Liczba zarażonych: " + stats.getTotalInfected());
        }
    }
}