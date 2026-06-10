package org.kowal.virus;

public class Disease {
    private String name = "DefaultDisease";
    private float infectivity = 0.4f;       // szansa zakażenia
    private float mortalityRate = 0.3f;    // szansa śmierci na turę
    private float climateResistance = 0.25f; // mniejsza transmisja w niekorzystnym klimacie
    private float recoveryRate = 0.4f;      // szansa wyzdrowienia na turę


    public float getInfectivity() {
        return infectivity;
    }

    public float getMortalityRate() {
        return mortalityRate;
    }

    public float getRecoveryRate() {
        return recoveryRate;
    }

    public float getClimateEffect(Climate climate) {

        switch (climate) {
            case COLD:
                return 1.0f - climateResistance;  // np. 10% mniej zakażeń
            case WARM:
                return 1.0f + climateResistance;  // np. 10% więcej zakażeń
            default:
                return 1.0f;
        }
    }


}
