package org.kowal.virus;


import java.util.List;
import java.util.ArrayList;
import java.util.Random;

public class World {

    private Region[][] regions;


    public void initialWorld(int width, int height) {
        regions=new Region[width][height];
        Random random = new Random();

        for(int x=0;x<width;x++){
            for(int y=0;y<height;y++){
                Region region=new Region(x,y,1000+random.nextInt(1000),Climate.values()[random.nextInt(Climate.values().length)],random.nextFloat(),0.5f+random.nextFloat()*0.5f);

                boolean atLeastOneTransportAdded = false;

                for (TransportType type : TransportType.values()) {
                    if (random.nextBoolean()) {
                        region.getConnections().put(type, new ArrayList<>());
                        atLeastOneTransportAdded = true;
                    }
                }

                if (!atLeastOneTransportAdded) {
                    TransportType randomType = TransportType.values()[random.nextInt(TransportType.values().length)];
                    region.getConnections().put(randomType, new ArrayList<>());
                }

                regions[x][y]=region;
            }
        }
    }

    public Region[][] getRegions() {
        return regions;
    }


    public List<Region> getAllRegions() {
        List<Region> all = new ArrayList<>();
        for (int i = 0; i < regions.length; i++) {
            for (int j = 0; j < regions[i].length; j++) {
                all.add(regions[i][j]);
            }
        }
        return all;
    }

    private List<Region> getNeighbors(Region r) {
        List<Region> neighbors = new ArrayList<>();
        int x = r.getX();
        int y = r.getY();

        if (x > 0) neighbors.add(regions[x - 1][y]);
        if (x < regions.length - 1) neighbors.add(regions[x + 1][y]);
        if (y > 0) neighbors.add(regions[x][y - 1]);
        if (y < regions[0].length - 1) neighbors.add(regions[x][y + 1]);

        return neighbors;
    }


    // zarazanie regionu
    private void infectRegion(Region source, Region target, boolean isAirConnection) {
        int healthy = target.getPopulation().get(PopulationStatus.HEALTHY);
        int recovered = target.getPopulation().get(PopulationStatus.RECOVERED);

        // wartosci infekcji dal zdrowych i wyleczonych
        int newInfectionsFromHealthy = Math.min(10 + (int)(healthy * 0.01), healthy);
        int newInfectionsFromRecovered = (int)(recovered * 0.00005);

        // jesli to polaczenie AIR daj szasne na zarazenie
        if (isAirConnection) {
            newInfectionsFromHealthy = (int)(newInfectionsFromHealthy * 0.035);
            newInfectionsFromRecovered = (int)(newInfectionsFromRecovered * 0.035);


        }

        // aktualizuj populację
        target.getPopulation().put(PopulationStatus.HEALTHY, healthy - newInfectionsFromHealthy);
        target.getPopulation().put(PopulationStatus.RECOVERED, recovered - newInfectionsFromRecovered);

        int currentInfected = target.getPopulation().get(PopulationStatus.INFECTED);
        target.getPopulation().put(PopulationStatus.INFECTED,
                currentInfected + newInfectionsFromHealthy + newInfectionsFromRecovered);

        if (newInfectionsFromHealthy > 0 || newInfectionsFromRecovered > 0) {
            target.setDisease(source.getDisease());
        }
    }


    public void updateSimulation() {
        List<Region> infectedRegions = new ArrayList<>();

        // znajdź wszystkie regiony z zakażonymi
        for (int x = 0; x < regions.length; x++) {
            for (int y = 0; y < regions[x].length; y++) {
                Region r = regions[x][y];
                if (r.getPopulation().get(PopulationStatus.INFECTED) > 0) {
                    infectedRegions.add(r);
                }
            }
        }

        // spróbuj zarazić sąsiadów
        for (Region r : infectedRegions) {
            List<Region> neighbors = getNeighbors(r);
            for (Region neighbor : neighbors) {
                infectRegion(r, neighbor, false); // false = nie jest to połączenie AIR
            }

            // spróbuj zarazić regiony z połączeniem AIR
            if (r.hasTransportType(TransportType.AIR)) {
                for (Region potentialTarget : getAllRegions()) {
                    // sprawdź czy to nie ten sam region i czy ma AIR
                    if (potentialTarget != r && potentialTarget.hasTransportType(TransportType.AIR)) {
                        PolicyStatus targetPolicy = potentialTarget.getPolicyStatus();
                        PolicyStatus sourcePolicy = r.getPolicyStatus();

                        if ((!targetPolicy.isLockdown() || !sourcePolicy.isLockdown()) &&
                                (targetPolicy.isBordersOpen() || sourcePolicy.isBordersOpen())) {

                            infectRegion(r, potentialTarget, true); // true = jest to połączenie AIR
                        }
                    }
                }
            }
        }


        for (int x = 0; x < regions.length; x++) {
            for (int y = 0; y < regions[x].length; y++) {
                Region r = regions[x][y];
                r.getPolicyStatus().updatePolicy(r);
                r.calculateInfections();
            }
        }

        for (int x = 0; x < regions.length; x++) {
            for (int y = 0; y < regions[x].length; y++) {
                Region r = regions[x][y];
                r.updatePopulation();
            }
        }
    }


    public String getMapStatus() {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < regions[0].length; y++) {
            for (int x = 0; x < regions.length; x++) {
                Region r = regions[x][y];
                int infected = r.getPopulation().get(PopulationStatus.INFECTED);
                int recovered = r.getPopulation().get(PopulationStatus.RECOVERED);
                int dead = r.getPopulation().get(PopulationStatus.DEAD);
                int healthy = r.getPopulation().get(PopulationStatus.HEALTHY);

                int total = healthy + infected + recovered + dead;

                // 1. Czarna kropka – ponad 40% martwych
                if (dead > total * 0.4) {
                    sb.append(" ⚫️ ");
                }
                // 2. Zielona – jeśli nie ma zarażonych i wszyscy są wyleczeni lub martwi
                else if (infected == 0 && healthy == 0) {
                    sb.append(" 🟢 ");
                }
                // 3. Biała – więcej wyleczonych niż zarażonych
                else if (recovered > infected) {
                    sb.append(" ⚪ ");
                }
                // 4. Czerwona – są zarażeni
                else if (infected > 0) {
                    sb.append(" 🔴 ");
                }
                // 5. Zielona – brak zakażeń, ale są zdrowi
                else {
                    sb.append(" 🟢 ");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }







}
