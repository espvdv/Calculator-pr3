/**
 * Калькулятор базових арифметичних операцій.
 * Некоректні вхідні значення (NaN, нескінченність, від'ємне число під коренем,
 * рядок замість числа, невідома операція) призводять до InvalidInputException,
 * ділення на нуль — до ArithmeticException.
 */
public class Calculator {

    public double add(double a, double b) throws InvalidInputException {
        validateNumbers(a, b);
        return a + b;
    }

    public double subtract(double a, double b) throws InvalidInputException {
        validateNumbers(a, b);
        return a - b;
    }

    public double multiply(double a, double b) throws InvalidInputException {
        validateNumbers(a, b);
        return a * b;
    }

    public double divide(double a, double b) throws InvalidInputException {
        validateNumbers(a, b);
        if (b == 0) {
            throw new ArithmeticException("Ділення на нуль неможливе!");
        }
        return a / b;
    }

    /** Квадратний корінь: аргумент не може бути меншим за нуль. */
    public double sqrt(double a) throws InvalidInputException {
        validateNumber(a);
        if (a < 0) {
            throw new InvalidInputException("Квадратний корінь з від'ємного числа неможливий: " + a);
        }
        return Math.sqrt(a);
    }

    /** Виконує операцію за її символом: +, -, *, / або sqrt (використовує лише перше число). */
    public double calculate(double a, double b, String operation) throws InvalidInputException {
        if (operation == null) {
            throw new InvalidInputException("Операцію не вказано");
        }
        switch (operation.trim()) {
            case "+":    return add(a, b);
            case "-":    return subtract(a, b);
            case "*":    return multiply(a, b);
            case "/":    return divide(a, b);
            case "sqrt": return sqrt(a);
            default:
                throw new InvalidInputException("Невідома операція: '" + operation + "'");
        }
    }

    /** Перетворює введений рядок на число; підтримує і крапку, і кому як десятковий роздільник. */
    public double parseNumber(String input) throws InvalidInputException {
        if (input == null || input.isBlank()) {
            throw new InvalidInputException("Порожнє значення замість числа");
        }
        try {
            double value = Double.parseDouble(input.trim().replace(',', '.'));
            validateNumber(value);
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("'" + input + "' не є числом");
        }
    }

    private void validateNumbers(double a, double b) throws InvalidInputException {
        validateNumber(a);
        validateNumber(b);
    }

    private void validateNumber(double x) throws InvalidInputException {
        if (Double.isNaN(x)) {
            throw new InvalidInputException("Число не може бути NaN");
        }
        if (Double.isInfinite(x)) {
            throw new InvalidInputException("Число не може бути нескінченним");
        }
    }
}
