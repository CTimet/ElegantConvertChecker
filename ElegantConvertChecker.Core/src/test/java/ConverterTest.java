import io.github.ctimetbukii.elegantconvertchecker.CoerceCastException;
import io.github.ctimetbukii.elegantconvertchecker.ConvertCastException;
import io.github.ctimetbukii.elegantconvertchecker.ConvertChecker;
import io.github.ctimetbukii.elegantconvertchecker.InterpretCastException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import static io.github.ctimetbukii.elegantconvertchecker.Converter.*;

class ConverterTest {
    @Test
    void testConvertTo() {
        assertEquals(123, convertToInt("123"));
        assertEquals(123f, convertToFloat("123"));
        assertTrue(convertToBool("true"));
        assertThrows(ConvertCastException.class, () -> convertToBool("True"));
        assertThrows(ConvertCastException.class, () -> convertToBool(""));
        assertEquals(TestEnum.Enum1, convertTo("Enum1", TestEnum.class));
    }

    @Test
    void testCoerceTo() {
        assertEquals(123, coerceToInt("123"));
        assertEquals(123f, coerceToFloat("123"));
        assertTrue(convertToBool("true"));
        assertThrows(NullPointerException.class, () -> coerceToInt(null));
        assertThrows(CoerceCastException.class, () -> coerceToInt("abc"));
        assertThrows(CoerceCastException.class, () -> coerceToInt(""));
    }

    @Test
    void testInterpretTo() {
        assertTrue(interpretToBool("t"));
        assertTrue(interpretToBool("T"));
        assertTrue(interpretToBool("y"));
        assertTrue(interpretToBool("Y"));
        assertTrue(interpretToBool("1"));
        ConvertChecker.getTrueInterpretableStrs().add("cc");
        assertTrue(interpretToBool("cc"));
        ConvertChecker.getTrueInterpretableStrs().remove("cc");
        assertThrows(InterpretCastException.class, () -> interpretToBool("cc"));
        assertEquals(123, interpretToInt("123"));
        assertEquals(123f, interpretToFloat("123"));
        assertEquals(123.13324234234123123123123, interpretToDouble("123.13324234234123123123123"));
        assertThrows(InterpretCastException.class, () -> interpretToFloat("123.13324234234123123123123"));
        assertEquals(TestEnum.Enum1, interpretTo("Enum1", TestEnum.class));
        assertThrows(InterpretCastException.class, () -> interpretTo("Enum1", Enum.class));
    }
}