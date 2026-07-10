import io.github.ctimetbukii.elegantconvertchecker.ConvertChecker;
import org.junit.jupiter.api.Test;

import static io.github.ctimetbukii.elegantconvertchecker.ConvertChecker.*;

public class ConvertCheckerTest {
    @Test
    public void testIsConvertible() {
        if (!isConvertible("123", Integer.class)) {
            throw new RuntimeException("Convertible 1");
        }
        if (!isConvertible("123.12", Float.class)) {
            throw new RuntimeException("Convertible 2");
        }
        if (!isConvertible("123.13324234234", Double.class)) {
            throw new RuntimeException("Convertible 3");
        }
        if (isConvertible("123.13324234234", Float.class)) {
            throw new RuntimeException("C 4");
        }
        if (!isConvertible("true", Boolean.class)) {
            throw new RuntimeException("C5");
        }
        if (isConvertible("True", Boolean.class)) {
            throw new RuntimeException("C6");
        }
        if (!isConvertible("Enum1", TestEnum.class)) {
            throw new RuntimeException("C7");
        }
        if (isConvertible("ENUM1", TestEnum.class)) {
            throw new RuntimeException("C8");
        }
        if (isConvertible("Enum1", Enum.class)) {
            throw new RuntimeException("C9");
        }
        if (!isConvertible("anything", Object.class)) {
            throw new RuntimeException("C10");
        }
        if (!isConvertible("anything", String.class)) {
            throw new RuntimeException("C11");
        }
    }
    
    @Test
    public void testIsCoercible() {
        if (!isCoercible("123", Integer.class)) {
            throw new RuntimeException("Coercible 1");
        }
        if (!isCoercible("123.12", Float.class)) {
            throw new RuntimeException("Coercible 2");
        }
        if (!isCoercible("123.13324234234", Double.class)) {
            throw new RuntimeException("Coercible 3");
        }
        if (!isCoercible("123.13324234234", Float.class)) {
            throw new RuntimeException("o4");
        }
        if (!isCoercible("true", Boolean.class)) {
            throw new RuntimeException("o5");
        }
        if (isCoercible("True", Boolean.class)) {
            throw new RuntimeException("o6");
        }
        if (!isCoercible("Enum1", TestEnum.class)) {
            throw new RuntimeException("o7");
        }
        if (isCoercible("ENUM1", TestEnum.class)) {
            throw new RuntimeException("o8");
        }
        if (isCoercible("Enum1", Enum.class)) {
            throw new RuntimeException("o9");
        }
        if (!isCoercible("anything", Object.class)) {
            throw new RuntimeException("o10");
        }
        if (!isCoercible("anything", String.class)) {
            throw new RuntimeException("o11");
        }
    }
    
    @Test
    public void testIsInterpretable() {
        if (!isInterpretable("123", Integer.class)) {
            throw new RuntimeException("Interpretable 1");
        }
        if (!isInterpretable("123.12", Float.class)) {
            throw new RuntimeException("Interpretable 2");
        }
        if (!isInterpretable("123.13324234234", Double.class)) {
            throw new RuntimeException("Interpretable 3");
        }
        if (isInterpretable("123.13324234234", Float.class)) {
            throw new RuntimeException("I 4");
        }
        if (!isInterpretable("true", Boolean.class)) {
            throw new RuntimeException("I5");
        }
        if (!isInterpretable("True", Boolean.class)) {
            throw new RuntimeException("I6");
        }
        if (!isInterpretable("T", boolean.class)
            || !isInterpretable("t", boolean.class)
            || !isInterpretable("y", boolean.class)
            || !isInterpretable("Y", boolean.class)
            || !isInterpretable("1", boolean.class)
            ||!isInterpretable("F", boolean.class)
            || !isInterpretable("f", boolean.class)
            || !isInterpretable("n", boolean.class)
            || !isInterpretable("N", boolean.class)
            || !isInterpretable("0", boolean.class)) {
            throw new RuntimeException("I6I");
        }
        if (!isInterpretable("Enum1", TestEnum.class)) {
            throw new RuntimeException("I7");
        }
        if (!isInterpretable("ENUM1", TestEnum.class)) {
            throw new RuntimeException("I8");
        }
        if (isInterpretable("Enum1", Enum.class)) {
            throw new RuntimeException("I9");
        }
        if (!isInterpretable("anything", Object.class)) {
            throw new RuntimeException("I10");
        }
        if (!isInterpretable("anything", String.class)) {
            throw new RuntimeException("I11");
        }

        ConvertChecker.getTrueInterpretableChars().add('9');
        if (!isInterpretable("9", Boolean.class)) {
            throw new RuntimeException("I12");
        }
        ConvertChecker.getTrueInterpretableChars().remove('9');
        if (isInterpretable("9", Boolean.class)) {
            throw new RuntimeException("I13");
        }
    }

}
