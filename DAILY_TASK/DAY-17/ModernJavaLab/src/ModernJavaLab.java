
import java.util.List;
import java.util.Set;
import java.util.Map;

public class ModernJavaLab {

    // ==========================================
    // 1. RECORDS WITH VALIDATION
    // ==========================================

    record Invoice(
            String invoiceNumber,
            String customerName,
            double amount) {

        // Compact constructor
        Invoice {
            if (invoiceNumber == null || invoiceNumber.isBlank()) {
                throw new IllegalArgumentException(
                    "Invoice number cannot be empty"
                );
            }

            if (customerName == null || customerName.isBlank()) {
                throw new IllegalArgumentException(
                    "Customer name cannot be empty"
                );
            }

            if (amount <= 0) {
                throw new IllegalArgumentException(
                    "Amount must be greater than zero"
                );
            }

            invoiceNumber = invoiceNumber.strip();
            customerName = customerName.strip();
        }
    }

    // ==========================================
    // 2. SEALED INTERFACE AND RECORDS
    // ==========================================

    sealed interface Shape
            permits Circle, Rectangle, Triangle {
    }

    record Circle(double radius) implements Shape {

        Circle {
            if (radius <= 0) {
                throw new IllegalArgumentException(
                    "Radius must be positive"
                );
            }
        }
    }

    record Rectangle(double length, double width)
            implements Shape {

        Rectangle {
            if (length <= 0 || width <= 0) {
                throw new IllegalArgumentException(
                    "Rectangle dimensions must be positive"
                );
            }
        }
    }

    record Triangle(double base, double height)
            implements Shape {

        Triangle {
            if (base <= 0 || height <= 0) {
                throw new IllegalArgumentException(
                    "Triangle dimensions must be positive"
                );
            }
        }
    }

    // ==========================================
    // 3. SEALED INTERFACE FOR INVOICE STATUS
    // ==========================================

    sealed interface InvoiceStatus
            permits Paid, Pending, Overdue {
    }

    record Paid() implements InvoiceStatus {
    }

    record Pending() implements InvoiceStatus {
    }

    record Overdue() implements InvoiceStatus {
    }

    // ==========================================
    // 4. MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("         MODERN JAVA LAB");
        System.out.println("         HCL TRAINING - DAY 17");
        System.out.println("======================================");

        demonstrateRecords();

        demonstrateSealedShapes();

        demonstratePatternMatching();

        demonstrateTextBlocks();

        demonstrateImmutableCollections();

        demonstrateModernStringMethods();

        demonstrateVar();

        System.out.println("\n======================================");
        System.out.println(" DAY-17 PROJECT COMPLETED SUCCESSFULLY");
        System.out.println("======================================");
    }

    // ==========================================
    // 5. RECORDS DEMONSTRATION
    // ==========================================

    private static void demonstrateRecords() {

        System.out.println("\n--- 1. RECORDS ---");

        Invoice invoice = new Invoice(
            "INV-1001",
            "Naveen",
            25000.00
        );

        System.out.println("Invoice Number: "
                + invoice.invoiceNumber());

        System.out.println("Customer: "
                + invoice.customerName());

        System.out.println("Amount: Rs. "
                + invoice.amount());

        // Records automatically provide toString().
        System.out.println("Complete Invoice: " + invoice);

        // Records automatically provide equals().
        Invoice anotherInvoice = new Invoice(
            "INV-1001",
            "Naveen",
            25000.00
        );

        System.out.println(
            "Invoices are equal: " +
            invoice.equals(anotherInvoice)
        );

        // Validation demonstration.
        try {

            Invoice invalidInvoice = new Invoice(
                "",
                "Naveen",
                -100
            );

        } catch (IllegalArgumentException e) {

            System.out.println(
                "Validation Error: " + e.getMessage()
            );
        }
    }

    // ==========================================
    // 6. SEALED SHAPES + SWITCH PATTERN MATCHING
    // ==========================================

    private static double calculateArea(Shape shape) {

        return switch (shape) {

            case Circle c ->
                Math.PI * c.radius() * c.radius();

            case Rectangle r ->
                r.length() * r.width();

            case Triangle t ->
                0.5 * t.base() * t.height();
        };
    }

    private static void demonstrateSealedShapes() {

        System.out.println("\n--- 2. SEALED SHAPES ---");

        List<Shape> shapes = List.of(
            new Circle(5),
            new Rectangle(10, 5),
            new Triangle(8, 6)
        );

        for (Shape shape : shapes) {

            System.out.printf(
                "%s Area: %.2f%n",
                shape.getClass().getSimpleName(),
                calculateArea(shape)
            );
        }
    }

    // ==========================================
    // 7. PATTERN MATCHING WITH INSTANCEOF
    // ==========================================

    private static void demonstratePatternMatching() {

        System.out.println("\n--- 3. PATTERN MATCHING ---");

        Object value = "Modern Java Features";

        if (value instanceof String text) {

            System.out.println(
                "String detected: " + text
            );

            System.out.println(
                "String length: " + text.length()
            );
        }

        // Invoice status using sealed types.
        InvoiceStatus status = new Paid();

        String statusMessage = switch (status) {

            case Paid p -> "Invoice has been paid.";

            case Pending p -> "Invoice payment is pending.";

            case Overdue o -> "Invoice payment is overdue.";
        };

        System.out.println("Invoice Status: " + statusMessage);
    }

    // ==========================================
    // 8. TEXT BLOCKS
    // ==========================================

    private static void demonstrateTextBlocks() {

        System.out.println("\n--- 4. TEXT BLOCKS ---");

        Invoice invoice = new Invoice(
            "INV-1002",
            "Naveen",
            15000.00
        );

        String emailTemplate = """
                Hello %s,

                Your invoice has been generated successfully.

                Invoice Number : %s
                Customer       : %s
                Amount         : Rs. %.2f

                Thank you for your purchase!

                Regards,
                Billing Team
                """.formatted(
                    invoice.customerName(),
                    invoice.invoiceNumber(),
                    invoice.customerName(),
                    invoice.amount()
                );

        System.out.println(emailTemplate);
    }

    // ==========================================
    // 9. IMMUTABLE COLLECTIONS
    // ==========================================

    private static void demonstrateImmutableCollections() {

        System.out.println("\n--- 5. IMMUTABLE COLLECTIONS ---");

        List<String> products = List.of(
            "Laptop",
            "Mobile",
            "Tablet"
        );

        Set<String> categories = Set.of(
            "Electronics",
            "Furniture",
            "Clothing"
        );

        Map<String, Double> prices = Map.of(
            "Laptop", 45000.00,
            "Mobile", 25000.00,
            "Tablet", 18000.00
        );

        System.out.println("Products: " + products);

        System.out.println("Categories: " + categories);

        System.out.println("Prices: " + prices);

        // Demonstrate immutability.
        try {

            products.add("Smart Watch");

        } catch (UnsupportedOperationException e) {

            System.out.println(
                "Cannot modify List.of(): " + e
            );
        }

        System.out.println(
            "Original products remain: " + products
        );
    }

    // ==========================================
    // 10. MODERN STRING METHODS
    // ==========================================

    private static void demonstrateModernStringMethods() {

        System.out.println("\n--- 6. MODERN STRING METHODS ---");

        String input = "   Naveen Java Training   ";

        // strip() removes leading and trailing whitespace.
        String cleaned = input.strip();

        System.out.println("Original: [" + input + "]");

        System.out.println("After strip(): [" + cleaned + "]");

        // isBlank() checks empty or whitespace-only strings.
        String blankInput = "    ";

        System.out.println(
            "Is blank: " + blankInput.isBlank()
        );

        // lines() converts text into a stream of lines.
        String message = """
                Welcome to Java
                Learn Modern APIs
                Practice Daily
                """;

        System.out.println("Using lines():");

        message.lines().forEach(System.out::println);

        // repeat() repeats a string.
        System.out.println(
            "Using repeat(): " + "Java ".repeat(3)
        );
    }

    // ==========================================
    // 11. VAR KEYWORD
    // ==========================================

    private static void demonstrateVar() {

        System.out.println("\n--- 7. VAR KEYWORD ---");

        var studentName = "Naveen";

        var studentAge = 22;

        var studentMarks = 89.5;

        System.out.println("Student: " + studentName);

        System.out.println("Age: " + studentAge);

        System.out.println("Marks: " + studentMarks);
    }
}
