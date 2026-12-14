package potato;

import potato.model.Potato;
import potato.model.RegularPotato;
import potato.model.SweetPotato;
import potato.storage.SaveManager;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Simple tests that need no extra library. Run this file's main method.
 * It checks NORMAL inputs, BOUNDARY values and INVALID inputs.
 */
public class PotatoTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws IOException {
        System.out.println("--- Normal cases ---");
        Potato spud = new RegularPotato("Spud");
        check("A new potato is alive", spud.isAlive());
        check("A new potato has 100 health", spud.getHealth() == 100);
        spud.water();
        check("Watering adds 20 water (60 -> 80)", spud.getWater() == 80);
        spud.sunbathe();
        check("Sunbathing adds 20 sun (60 -> 80)", spud.getSun() == 80);
        check("Sunbathing removes 5 water (80 -> 75)", spud.getWater() == 75);
        spud.tick();
        check("One tick makes the potato 1 older", spud.getAge() == 1);

        Potato regular = new RegularPotato("A");
        Potato sweet = new SweetPotato("B");
        for (int i = 0; i < 10; i++) {
            regular.tick();
            sweet.tick();
        }
        check("Sweet potato loses sun faster than regular (polymorphism)", sweet.getSun() < regular.getSun());

        System.out.println("--- Boundary cases ---");
        Potato wet = new RegularPotato("Wet");
        wet.water();
        wet.water();
        wet.water();
        check("Water never goes above 100", wet.getWater() == 100);
        check("limit(150) gives 100", Potato.limit(150) == 100);
        check("limit(-5) gives 0", Potato.limit(-5) == 0);
        check("limit(0) gives 0", Potato.limit(0) == 0);
        check("limit(100) gives 100", Potato.limit(100) == 100);

        Potato forgotten = new SweetPotato("Forgotten");
        for (int i = 0; i < 200; i++) {
            forgotten.tick();
        }
        check("A potato with no care dies", !forgotten.isAlive());
        check("Sun never goes below 0", forgotten.getSun() == 0);

        System.out.println("--- Invalid cases ---");
        check("An empty name is rejected", throwsException(() -> new RegularPotato("   ")));
        check("A null name is rejected", throwsException(() -> new RegularPotato(null)));
        check("A name longer than 20 letters is rejected",
                throwsException(() -> new RegularPotato("ThisNameIsWayTooLongForAPotato")));
        check("A name of exactly 20 letters is allowed", !throwsException(() -> new RegularPotato("ABCDEFGHIJKLMNOPQRST")));
        check("An unknown type is rejected", throwsException(() -> Potato.create("Golden Potato", "X")));
        check("A dead potato cannot be watered", throwsException(() -> forgotten.water()));

        System.out.println("--- Save file ---");
        SaveManager saveManager = new SaveManager("test-save.txt");
        Potato original = new SweetPotato("Sweetie");
        original.tick();
        saveManager.save(original);
        Potato loaded = saveManager.load();
        check("Loaded potato has the same type", loaded instanceof SweetPotato);
        check("Loaded potato has the same name", loaded.getName().equals("Sweetie"));
        check("Loaded potato has the same water", loaded.getWater() == original.getWater());
        check("Loaded potato has the same age", loaded.getAge() == 1);

        try (FileWriter writer = new FileWriter("test-save.txt")) {
            writer.write("Sweet Potato\nSweetie\nnot-a-number\n");
        }
        boolean brokenFileRejected = false;
        try {
            saveManager.load();
        } catch (IOException e) {
            brokenFileRejected = true;
        }
        check("A broken save file gives a clear error", brokenFileRejected);
        new File("test-save.txt").delete();

        System.out.println();
        System.out.println("Passed: " + passed + "   Failed: " + failed);
    }

    /** Prints PASS or FAIL for one test. */
    private static void check(String testName, boolean result) {
        if (result) {
            passed++;
            System.out.println("PASS  " + testName);
        } else {
            failed++;
            System.out.println("FAIL  " + testName);
        }
    }

    /** Returns true if the code throws an exception (which is what we want for invalid input). */
    private static boolean throwsException(Runnable code) {
        try {
            code.run();
            return false;
        } catch (RuntimeException e) {
            return true;
        }
    }
}
