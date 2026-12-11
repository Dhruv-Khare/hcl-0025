/**
 * Task 3: Liskov Substitution Principle (LSP) + Interface Segregation Principle (ISP)
 *
 * Part 1 (LSP - Bird):
 *   Problem: A Bird base class with fly() breaks when Penguin extends Bird and throws
 *   UnsupportedOperationException.
 *   Fix: Keep common behavior in Bird, and separate capabilities into Flyable and Swimmable.
 *
 * Part 2 (ISP - Machine):
 *   Problem: A fat Machine interface with print(), scan(), and fax() forces a SimplePrinter
 *   to implement methods it doesn't support.
 *   Fix: Segregate into Printer, Scanner, and Fax interfaces.
 */

// --- Part 1: LSP (Bird Example) ---
abstract class Bird {
    private final String name;

    protected Bird(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void eat() {
        System.out.println(name + " is eating.");
    }
}

interface Flyable {
    void fly();
}

interface Swimmable {
    void swim();
}

class Sparrow extends Bird implements Flyable {
    public Sparrow() {
        super("Sparrow");
    }

    @Override
    public void fly() {
        System.out.println(getName() + " is flying high.");
    }
}

class Penguin extends Bird implements Swimmable {
    public Penguin() {
        super("Penguin");
    }

    @Override
    public void swim() {
        System.out.println(getName() + " is swimming fast.");
    }
}

// --- Part 2: ISP (Machine Example) ---
interface Printer {
    void print(String document);
}

interface Scanner {
    void scan(String document);
}

interface Fax {
    void fax(String document);
}

class SimplePrinter implements Printer {
    @Override
    public void print(String document) {
        System.out.println("[SimplePrinter] Printing: " + document);
    }
}

class MultiFunctionPrinter implements Printer, Scanner, Fax {
    @Override
    public void print(String document) {
        System.out.println("[MFP] Printing: " + document);
    }

    @Override
    public void scan(String document) {
        System.out.println("[MFP] Scanning: " + document);
    }

    @Override
    public void fax(String document) {
        System.out.println("[MFP] Faxing: " + document);
    }
}

public class Task3_LSP_ISP {
    private static void makeItFly(Flyable bird) {
        bird.fly();
    }

    private static void makeItSwim(Swimmable bird) {
        bird.swim();
    }

    public static void main(String[] args) {
        System.out.println("=== LSP: Bird Example ===");
        Sparrow sparrow = new Sparrow();
        Penguin penguin = new Penguin();

        sparrow.eat();
        makeItFly(sparrow);

        penguin.eat();
        makeItSwim(penguin);

        System.out.println("\n=== ISP: Machine Example ===");
        Printer simplePrinter = new SimplePrinter();
        simplePrinter.print("Invoice.pdf");

        MultiFunctionPrinter mfp = new MultiFunctionPrinter();
        mfp.print("Report.pdf");
        mfp.scan("Contract.pdf");
        mfp.fax("OrderForm.pdf");
    }
}
