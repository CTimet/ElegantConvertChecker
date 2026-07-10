import io.github.ctimetbukii.elegantconvertchecker.ConvertChecker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link ConvertChecker}. All assertions use JUnit 5 standard
 * methods and preserve the original test logic.
 */
class ConvertCheckerTest {

    @Test
    void testIsConvertible() {
        assertTrue(ConvertChecker.isConvertible("123", Integer.class));
        assertTrue(ConvertChecker.isConvertible("123.12", Float.class));
        assertTrue(ConvertChecker.isConvertible("123.13324234234", Double.class));
        assertFalse(ConvertChecker.isConvertible("123.13324234234", Float.class));
        assertTrue(ConvertChecker.isConvertible("true", Boolean.class));
        assertFalse(ConvertChecker.isConvertible("True", Boolean.class));
        assertTrue(ConvertChecker.isConvertible("Enum1", TestEnum.class));
        assertFalse(ConvertChecker.isConvertible("ENUM1", TestEnum.class));
        assertFalse(ConvertChecker.isConvertible("Enum1", Enum.class));
        assertTrue(ConvertChecker.isConvertible("anything", Object.class));
        assertTrue(ConvertChecker.isConvertible("anything", String.class));
    }

    @Test
    void testIsCoercible() {
        assertTrue(ConvertChecker.isCoercible("123", Integer.class));
        assertTrue(ConvertChecker.isCoercible("123.12", Float.class));
        assertTrue(ConvertChecker.isCoercible("123.13324234234", Double.class));
        assertTrue(ConvertChecker.isCoercible("123.13324234234", Float.class));
        assertTrue(ConvertChecker.isCoercible("true", Boolean.class));
        assertFalse(ConvertChecker.isCoercible("True", Boolean.class));
        assertTrue(ConvertChecker.isCoercible("Enum1", TestEnum.class));
        assertFalse(ConvertChecker.isCoercible("ENUM1", TestEnum.class));
        assertFalse(ConvertChecker.isCoercible("Enum1", Enum.class));
        assertTrue(ConvertChecker.isCoercible("anything", Object.class));
        assertTrue(ConvertChecker.isCoercible("anything", String.class));
    }

    @Test
    void testIsInterpretable() {
        assertTrue(ConvertChecker.isInterpretable("123", Integer.class));
        assertTrue(ConvertChecker.isInterpretable("123.12", Float.class));
        assertTrue(ConvertChecker.isInterpretable("123.13324234234", Double.class));
        assertFalse(ConvertChecker.isInterpretable("123.13324234234", Float.class));
        assertTrue(ConvertChecker.isInterpretable("true", Boolean.class));
        assertTrue(ConvertChecker.isInterpretable("True", Boolean.class));

        // single‑char lenient booleans
        assertTrue(ConvertChecker.isInterpretable("T", boolean.class));
        assertTrue(ConvertChecker.isInterpretable("t", boolean.class));
        assertTrue(ConvertChecker.isInterpretable("y", boolean.class));
        assertTrue(ConvertChecker.isInterpretable("Y", boolean.class));
        assertTrue(ConvertChecker.isInterpretable("1", boolean.class));
        assertTrue(ConvertChecker.isInterpretable("F", boolean.class));
        assertTrue(ConvertChecker.isInterpretable("f", boolean.class));
        assertTrue(ConvertChecker.isInterpretable("n", boolean.class));
        assertTrue(ConvertChecker.isInterpretable("N", boolean.class));
        assertTrue(ConvertChecker.isInterpretable("0", boolean.class));

        assertTrue(ConvertChecker.isInterpretable("Enum1", TestEnum.class));
        assertTrue(ConvertChecker.isInterpretable("ENUM1", TestEnum.class));
        assertFalse(ConvertChecker.isInterpretable("Enum1", Enum.class));
        assertTrue(ConvertChecker.isInterpretable("anything", Object.class));
        assertTrue(ConvertChecker.isInterpretable("anything", String.class));

        // dynamic modification of interpretable characters
        ConvertChecker.getTrueInterpretableStrs().add("9");
        assertTrue(ConvertChecker.isInterpretable("9", Boolean.class));
        ConvertChecker.getTrueInterpretableStrs().remove("9");
        assertFalse(ConvertChecker.isInterpretable("9", Boolean.class));
    }
}