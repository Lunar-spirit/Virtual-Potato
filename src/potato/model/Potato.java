package potato.model;

import java.awt.Color;

/**
 * The parent class of every potato.
 *
 * OOP concepts used here:
 *  - ABSTRACTION:   the class is "abstract", so you cannot create a plain Potato.
 *                   You must create a RegularPotato or a SweetPotato.
 *  - ENCAPSULATION: all stats are private. They can only change through the
 *                   methods below, which always keep them between 0 and 100.
 *  - POLYMORPHISM:  each child class gives its own answer to the abstract
 *                   methods (getWaterLoss, getSunLoss, ...), so each type
 *                   of potato behaves differently.
 */
public abstract class Potato {

    // ---------- Private data (encapsulation) ----------
    private String name;
    private int water = 60;
    private int sun = 60;
    private int happiness = 70;
    private int health = 100;
    private int age = 0;

    /** Constructor: every potato must have a name. */
    public Potato(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A potato needs a name!");
        }
        if (name.trim().length() > 20) {
            throw new IllegalArgumentException("That name is too long (max 20 letters).");
        }
        this.name = name.trim();
    }

    // ---------- Abstract methods: each child class must write these ----------

    /** How much water the potato loses every second. */
    public abstract int getWaterLoss();

    /** How much sunlight the potato loses every second. */
    public abstract int getSunLoss();

    /** The name of this type, for example "Sweet Potato". */
    public abstract String getType();

    /** The skin colour used to draw this potato. */
    public abstract Color getColor();

    // ---------- Creating a potato from its type name ----------

    /** Makes the right kind of potato from a type name (used by the game and the save file). */
    public static Potato create(String type, String name) {
        if ("Regular Potato".equals(type)) {
            return new RegularPotato(name);
        } else if ("Sweet Potato".equals(type)) {
            return new SweetPotato(name);
        } else {
            throw new IllegalArgumentException("Unknown potato type: " + type);
        }
    }

    // ---------- Game logic ----------

    /** Called once every second: the potato gets older and needs more care. */
    public void tick() {
        if (!isAlive()) {
            return;
        }
        age++;
        water = limit(water - getWaterLoss());
        sun = limit(sun - getSunLoss());
        happiness = limit(happiness - 1);

        // If any stat is in the danger zone, the potato loses health.
        // If everything is fine, it slowly heals.
        if (isInDanger()) {
            health = limit(health - 5);
        } else {
            health = limit(health + 1);
        }
    }

    /** True if water or sun is too low/high, or the potato is very unhappy. */
    public boolean isInDanger() {
        return water < 20 || water > 90
            || sun < 20 || sun > 90
            || happiness < 20;
    }

    // ---------- Things the player can do ----------
    // water() and water(int) have the same name but different parameters:
    // this is METHOD OVERLOADING.

    public String water() {
        return water(20);
    }

    public String water(int amount) {
        checkAlive();
        water = limit(water + amount);
        return name + " got " + amount + " water.";
    }

    public String sunbathe() {
        checkAlive();
        sun = limit(sun + 20);
        water = limit(water - 5);   // the sun dries the potato a little
        return name + " is enjoying the sun.";
    }

    public String pet() {
        return pet(15);
    }

    public String pet(int amount) {
        checkAlive();
        happiness = limit(happiness + amount);
        return name + " feels loved.";
    }

    /** Throws our own exception if someone tries to care for a dead potato. */
    private void checkAlive() {
        if (!isAlive()) {
            throw new PotatoDeadException(name + " is gone. Click 'New Potato' to start again.");
        }
    }

    /** Keeps any number between 0 and 100. */
    public static int limit(int value) {
        if (value < 0) {
            return 0;
        }
        if (value > 100) {
            return 100;
        }
        return value;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public String getMood() {
        if (!isAlive()) return "Dead";
        if (health < 40) return "Sick";
        if (happiness > 60) return "Happy";
        if (happiness < 30) return "Sad";
        return "Okay";
    }

    // ---------- Getters (no public setters: encapsulation) ----------

    public String getName() { return name; }
    public int getWater() { return water; }
    public int getSun() { return sun; }
    public int getHappiness() { return happiness; }
    public int getHealth() { return health; }
    public int getAge() { return age; }

    /** Used only when loading a save file. Values are still kept between 0 and 100. */
    public void setStats(int water, int sun, int happiness, int health, int age) {
        this.water = limit(water);
        this.sun = limit(sun);
        this.happiness = limit(happiness);
        this.health = limit(health);
        this.age = Math.max(0, age);
    }

    @Override
    public String toString() {
        return name + " the " + getType();
    }
}
