import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Калькулятор")
class CalculatorTest {

    private static final double DELTA = 1e-9;
    private Calculator calc;

    @BeforeEach
    void setUp() {
        calc = new Calculator();
    }

    @Nested
    @DisplayName("Арифметичні операції")
    class Arithmetic {

        @Test
        void addition() throws InvalidInputException {
            assertEquals(5.0, calc.add(2, 3), DELTA);
            assertEquals(-1.5, calc.add(-3, 1.5), DELTA);
        }

        @Test
        void subtraction() throws InvalidInputException {
            assertEquals(6.0, calc.subtract(10, 4), DELTA);
            assertEquals(-6.0, calc.subtract(4, 10), DELTA);
        }

        @Test
        void multiplication() throws InvalidInputException {
            assertEquals(12.0, calc.multiply(3, 4), DELTA);
            assertEquals(0.0, calc.multiply(123, 0), DELTA);
        }

        @Test
        void division() throws InvalidInputException {
            assertEquals(5.0, calc.divide(10, 2), DELTA);
            assertEquals(0.5, calc.divide(1, 2), DELTA);
        }

        @Test
        void squareRoot() throws InvalidInputException {
            assertEquals(3.0, calc.sqrt(9), DELTA);
            assertEquals(0.0, calc.sqrt(0), DELTA);
        }

        @ParameterizedTest(name = "{0} {2} {1} = {3}")
        @CsvSource({
                "2,   3,   +,    5",
                "10,  4,   -,    6",
                "3,   4,   *,    12",
                "9,   3,   /,    3",
                "16,  0,   sqrt, 4"
        })
        void calculateByOperationSymbol(double a, double b, String op, double expected) throws InvalidInputException {
            assertEquals(expected, calc.calculate(a, b, op), DELTA);
        }
    }

    @Nested
    @DisplayName("Ділення на нуль")
    class DivisionByZero {

        @Test
        void divideByZeroThrowsArithmeticException() {
            ArithmeticException e = assertThrows(ArithmeticException.class, () -> calc.divide(5, 0));
            assertEquals("Ділення на нуль неможливе!", e.getMessage());
        }

        @Test
        void divideByNegativeZeroThrowsArithmeticException() {
            assertThrows(ArithmeticException.class, () -> calc.divide(5, -0.0));
        }

        @Test
        void divideZeroByZeroThrowsArithmeticException() {
            assertThrows(ArithmeticException.class, () -> calc.calculate(0, 0, "/"));
        }
    }

    @Nested
    @DisplayName("Невірні вхідні дані (рядки замість чисел)")
    class InvalidStrings {

        @ParameterizedTest(name = "\"{0}\" не є числом")
        @ValueSource(strings = {"abc", "п'ять", "1.2.3", "12a", "--5", "+"})
        void notANumberThrowsInvalidInputException(String input) {
            InvalidInputException e = assertThrows(InvalidInputException.class, () -> calc.parseNumber(input));
            assertTrue(e.getMessage().contains(input), "Повідомлення має містити введений рядок");
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   "})
        void blankInputThrowsInvalidInputException(String input) {
            assertThrows(InvalidInputException.class, () -> calc.parseNumber(input));
        }

        @Test
        void nullInputThrowsInvalidInputException() {
            assertThrows(InvalidInputException.class, () -> calc.parseNumber(null));
        }

        @Test
        void textualNaNAndInfinityAreRejected() {
            assertThrows(InvalidInputException.class, () -> calc.parseNumber("NaN"));
            assertThrows(InvalidInputException.class, () -> calc.parseNumber("Infinity"));
        }

        @ParameterizedTest(name = "\"{0}\" -> {1}")
        @CsvSource(delimiter = ';', value = {"42; 42", "-7.5; -7.5", "3,25; 3.25", " 10 ; 10"})
        void validNumbersAreParsed(String input, double expected) throws InvalidInputException {
            assertEquals(expected, calc.parseNumber(input), DELTA);
        }
    }

    @Nested
    @DisplayName("Власне виключення InvalidInputException")
    class CustomException {

        @Test
        void negativeSquareRoot() {
            InvalidInputException e = assertThrows(InvalidInputException.class, () -> calc.sqrt(-4));
            assertTrue(e.getMessage().contains("від'ємного"));
        }

        @Test
        void nanArgument() {
            assertThrows(InvalidInputException.class, () -> calc.add(Double.NaN, 5));
            assertThrows(InvalidInputException.class, () -> calc.divide(1, Double.NaN));
        }

        @Test
        void infiniteArgument() {
            assertThrows(InvalidInputException.class, () -> calc.multiply(Double.POSITIVE_INFINITY, 2));
            assertThrows(InvalidInputException.class, () -> calc.subtract(1, Double.NEGATIVE_INFINITY));
        }

        @Test
        void unknownOperation() {
            InvalidInputException e = assertThrows(InvalidInputException.class, () -> calc.calculate(1, 2, "%"));
            assertTrue(e.getMessage().contains("%"));
        }

        @Test
        void missingOperation() {
            assertThrows(InvalidInputException.class, () -> calc.calculate(1, 2, null));
        }

        @Test
        void invalidInputExceptionIsChecked() {
            assertTrue(Exception.class.isAssignableFrom(InvalidInputException.class));
            assertFalse(RuntimeException.class.isAssignableFrom(InvalidInputException.class),
                    "Власне виключення має бути перевірюваним (checked)");
        }
    }
}
