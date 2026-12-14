package potato.model;

import java.awt.Color;

/**
 * The classic potato. Balanced needs, good for beginners.
 * INHERITANCE: RegularPotato "is a" Potato, so it gets all of Potato's code.
 */
public class RegularPotato extends Potato {

    public RegularPotato(String name) {
        super(name);   // calls the Potato constructor
    }

    @Override
    public int getWaterLoss() {
        return 2;
    }

    @Override
    public int getSunLoss() {
        return 2;
    }

    @Override
    public String getType() {
        return "Regular Potato";
    }

    @Override
    public Color getColor() {
        return new Color(200, 160, 100);   // light brown
    }
}
