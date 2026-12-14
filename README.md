# Virtual Potato

A Java Swing game: adopt a potato and keep it alive. Every second it loses
water, sun and happiness. If any of them gets too low or too high, it loses health.
Keep it alive until age 120 to win.

Plain Java only: no extra libraries. Needs JDK 17 or newer.

## Folder layout

```
virtual-potato-organised/
├── src/                        source code
│   └── potato/
│       ├── Main.java           starts the game
│       ├── model/              the potato itself (the OOP part)
│       │   ├── Potato.java             abstract parent class
│       │   ├── RegularPotato.java      child class
│       │   ├── SweetPotato.java        child class
│       │   └── PotatoDeadException.java  custom exception
│       ├── storage/
│       │   └── SaveManager.java        save / load a text file
│       └── ui/
│           ├── GameWindow.java         window, buttons, bars, timer
│           └── PotatoPanel.java        draws the potato
└── test/
    └── potato/
        └── PotatoTest.java     25 tests: normal, boundary and invalid inputs
```

## How to run

**VS Code:** open this folder, press **F5**, pick **Run Virtual Potato**.
Pick **Run Tests** to run the tests. To see the packages like in NetBeans,
open the **Java Projects** section at the bottom of the Explorer sidebar.

**NetBeans:** File → New Project → Java with Ant → *Java Project with Existing Sources*.
Add `src` as the Source Package Folder and `test` as the Test Package Folder.
Set the main class to `potato.Main` and press Run.

**Terminal (PowerShell), from this folder:**

```
javac -d bin src\potato\*.java src\potato\model\*.java src\potato\storage\*.java src\potato\ui\*.java test\potato\*.java
java -cp bin potato.Main
java -cp bin potato.PotatoTest
```

The game saves to `potato-save.txt` when you close the window.

## Classes (9 files)

| File | What it does | OOP / Java concept |
|---|---|---|
| `model/Potato.java` | Parent class: stats, ticking, care actions | Abstraction, encapsulation, method overloading |
| `model/RegularPotato.java` | Balanced potato | Inheritance, method overriding |
| `model/SweetPotato.java` | Needs more sun, less water | Inheritance, polymorphism |
| `model/PotatoDeadException.java` | Error when caring for a dead potato | Custom exception |
| `storage/SaveManager.java` | Saves and loads a text file | File handling, exception handling |
| `ui/PotatoPanel.java` | Draws the potato and its face | Inheritance (`extends JPanel`), Graphics |
| `ui/GameWindow.java` | Window, buttons, bars, timer, random events | Swing GUI, event handling, `Random` |
| `Main.java` | Starts the game | Program entry point |
| `test/PotatoTest.java` | 25 tests: normal, boundary and invalid inputs | Testing |

## How to play

| Button | Effect |
|---|---|
| Water | +20 water |
| Sunbathe | +20 sun, -5 water |
| Pet | +15 happiness |
| New Potato | Start again with a new potato |

Danger zone (bar turns red): water or sun below 20 or above 90, happiness below 20.
Random events: rain (+15 water) and a kid's compliment (+10 happiness).
Potato names must be 1 to 20 letters.
