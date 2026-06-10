package org.kowal.virus;

public class PolicyStatus {
    private boolean lockdown;
    private boolean bordersOpen;
    private boolean vaccinationProgram;
    private int policyDuration;

    public PolicyStatus(boolean lockdown, boolean bordersOpen, boolean vaccinationProgram) {
        this.lockdown = lockdown;
        this.bordersOpen = bordersOpen;
        this.vaccinationProgram = vaccinationProgram;
        this.policyDuration = 0;
    }

    public void updatePolicy(Region region) {
        policyDuration++;

        // aktualizuje polityke w zależności od sytuacji
        int infected = region.getPopulation().get(PopulationStatus.INFECTED);
        int total = region.getPopulation().values().stream().mapToInt(Integer::intValue).sum();
        float infectionRate = (float)infected / total;

        if (infectionRate > 0.3 && !lockdown) {
            // lockdown jeśli ponad 30% populacji jest zarażonych
            lockdown = true;
            policyDuration = 0;
        } else if (infectionRate < 0.05 && lockdown && policyDuration > 5) {
            lockdown = false;
        }
        if(infectionRate > 0.2 ) {
            bordersOpen = false;
        }
        else if (infectionRate < 0.2 && lockdown && policyDuration > 5) {
            bordersOpen = true;
        }

        if (infectionRate > 0.3 && !vaccinationProgram) {
            vaccinationProgram = true;
        }
    }


    public boolean isLockdown() {return lockdown;}

    public boolean isBordersOpen() {
        return bordersOpen;
    }

    public boolean isVaccinationProgram() {
        return vaccinationProgram;
    }


}
