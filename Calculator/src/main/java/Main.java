import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        Calculator calculator = new Calculator();

        System.out.println("=== Калькулятор ===");
        try {
            System.out.print("Введіть перше число: ");
            double a = calculator.parseNumber(scanner.next());

            System.out.print("Введіть друге число: ");
            double b = calculator.parseNumber(scanner.next());

            System.out.print("Введіть операцію (+, -, *, /, sqrt — корінь з першого числа): ");
            String operation = scanner.next();

            double result = calculator.calculate(a, b, operation);
            if (operation.equals("sqrt")) {
                System.out.println("Результат: sqrt(" + a + ") = " + result);
            } else {
                System.out.println("Результат: " + a + " " + operation + " " + b + " = " + result);
            }
        } catch (ArithmeticException e) {
            System.out.println("Помилка: " + e.getMessage());
        } catch (InvalidInputException e) {
            System.out.println("Помилка вхідних даних: " + e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println("Помилка: дані не введено");
        } finally {
            System.out.println("=== Обробку запиту завершено ===");
            scanner.close();
        }
    }
}
