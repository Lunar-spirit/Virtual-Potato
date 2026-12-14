package potato.model;

import java.awt.Color;

/**
 * Harder mode: needs lots of sun, but needs less water.
 * It overrides the same methods as RegularPotato with different numbers,
 * so the game treats both as a "Potato" but they behave differently (POLYMORPHISM).
 */
public class SweetPotato extends Potato {

    public SweetPotato(String name) {
        super(name);
    }

    @Override
    public int getWaterLoss() {
        return 1;
    }

    @Override
    public int getSunLoss() {
        return 3;
    }

    @Override
    public String getType() {
        return "Sweet Potato";
    }

    @Override
    public Color getColor() {
        return new Color(217, 120, 62);    // orange
    }
}
