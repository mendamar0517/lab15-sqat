package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculatorTest {

    private final Calculator calc = new Calculator();

    @Test
    @DisplayName("add: эерэг тоонууд")
    void addPositive() {
        assertEquals(5, calc.add(2, 3));
    }

    @Test
    @DisplayName("add: сөрөг тоо")
    void addNegative() {
        assertEquals(-1, calc.add(2, -3));
    }

    @Test
    @DisplayName("subtract: энгийн тохиолдол")
    void subtractBasic() {
        assertEquals(4, calc.subtract(7, 3));
    }

    @Test
    @DisplayName("subtract: үр дүн сөрөг")
    void subtractNegativeResult() {
        assertEquals(-4, calc.subtract(3, 7));
    }

    @Test
    @DisplayName("multiply: эерэг тоонууд")
    void multiplyPositive() {
        assertEquals(12, calc.multiply(3, 4));
    }

    @Test
    @DisplayName("multiply: 0-ээр үржих (хязгаарын утга)")
    void multiplyByZero() {
        assertEquals(0, calc.multiply(0, 7));
        assertEquals(0, calc.multiply(7, 0));
    }

    @Test
    @DisplayName("multiply: нэг сөрөг үржигдэхүүн")
    void multiplyNegative() {
        assertEquals(-12, calc.multiply(-3, 4));
    }

    @Test
    @DisplayName("multiply: хоёр сөрөг -> эерэг")
    void multiplyTwoNegatives() {
        assertEquals(6, calc.multiply(-2, -3));
    }

    @Test
    @DisplayName("divide: үлдэгдэлгүй хуваалт")
    void divideExact() {
        assertEquals(5, calc.divide(10, 2));
    }

    @Test
    @DisplayName("divide: сөрөг хуваагдагч таслагдана, -7 / 2 = -3")
    void divideTruncatesNegative() {
        assertEquals(-3, calc.divide(-7, 2));
    }

    @Test
    @DisplayName("divide: сөрөг хуваагч, 7 / -2 = -3")
    void divideByNegative() {
        assertEquals(-3, calc.divide(7, -2));
    }

    @Test
    @DisplayName("divide: 0-д хуваахад IllegalArgumentException")
    void divideByZeroThrows() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> calc.divide(5, 0));
        assertEquals("0-д хуваах боломжгүй", ex.getMessage());
    }

    @Test
    @DisplayName("divide: Integer.MIN_VALUE / -1 overflow -> MIN_VALUE")
    void divideMinValueByMinusOneOverflows() {
        assertEquals(Integer.MIN_VALUE, calc.divide(Integer.MIN_VALUE, -1));
    }

    @Test
    @DisplayName("percentOf: 25 нь 200-ийн 12.5%")
    void percentOfBasic() {
        assertEquals(12.5, calc.percentOf(25, 200), 1e-9);
    }

    @Test
    @DisplayName("percentOf: сөрөг хуваагдагч")
    void percentOfNegative() {
        assertEquals(-25.0, calc.percentOf(-50, 200), 1e-9);
    }

    @Test
    @DisplayName("percentOf: b == 0 салаа -> 0")
    void percentOfZeroDivisorReturnsZero() {
        assertEquals(0.0, calc.percentOf(5, 0), 1e-9);
    }
}
