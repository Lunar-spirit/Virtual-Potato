package potato.storage;

import potato.model.Potato;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * FILE HANDLING: saves the potato to a text file and loads it back.
 *
 * The file has one value per line, for example:
 *   Sweet Potato
 *   Sweetie
 *   58      (water)
 *   57      (sun)
 *   69      (happiness)
 *   100     (health)
 *   12      (age)
 */
public class SaveManager {

    private File file;

    public SaveManager(String fileName) {
        this.file = new File(fileName);
    }

    public boolean hasSave() {
        return file.exists();
    }

    public void save(Potato potato) throws IOException {
        // "try-with-resources": the file is closed automatically at the end
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.println(potato.getType());
            out.println(potato.getName());
            out.println(potato.getWater());
            out.println(potato.getSun());
            out.println(potato.getHappiness());
            out.println(potato.getHealth());
            out.println(potato.getAge());
        }
    }

    public Potato load() throws IOException {
        try (Scanner in = new Scanner(file)) {
            String type = in.nextLine();
            String name = in.nextLine();
            Potato potato = Potato.create(type, name);

            int water = Integer.parseInt(in.nextLine().trim());
            int sun = Integer.parseInt(in.nextLine().trim());
            int happiness = Integer.parseInt(in.nextLine().trim());
            int health = Integer.parseInt(in.nextLine().trim());
            int age = Integer.parseInt(in.nextLine().trim());
            potato.setStats(water, sun, happiness, health, age);
            return potato;
        } catch (RuntimeException e) {
            // A missing line, a word instead of a number, or an unknown type
            // all mean the file is broken.
            throw new IOException("Save file is broken: " + e.getMessage());
        }
    }
}
