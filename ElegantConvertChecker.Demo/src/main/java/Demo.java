import io.github.ctimetbukii.elegantconvertchecker.CoerceCastException;
import io.github.ctimetbukii.elegantconvertchecker.ConvertCastException;
import io.github.ctimetbukii.elegantconvertchecker.Converter;
import io.github.ctimetbukii.elegantconvertchecker.InterpretCastException;

import java.util.Optional;

/**
 * A demonstration of the {@link Converter} utility class.
 * <p>
 * Covers all four conversion strategies:
 * <ul>
 *   <li>Strict ({@code convert})</li>
 *   <li>Lenient ({@code coerce})</li>
 *   <li>Interpretive ({@code interpret})</li>
 *   <li>Combined ({@code coerceOrInterpret})</li>
 * </ul>
 * For each strategy, examples for primitive types, wrapper types, enums,
 * and handling of empty strings and failures are provided.
 */
public class Demo {

    // A sample enum for demonstration
    public enum Color {
        RED, GREEN, BLUE
    }

    public static void main(String[] args) {
        System.out.println("=== Converter Demo ===\n");

        demoStrict();
        demoLenient();
        demoInterpretive();
        demoCombined();
        demoEmptyAndNull();
        demoEnumSupport();
    }

    // ---------- Strict conversion ----------
    private static void demoStrict() {
        System.out.println("--- Strict Conversion (convert) ---");

        // Direct throwing methods
        int i = Converter.convertToInt("42");
        System.out.println("convertToInt(\"42\") = " + i);

        double d = Converter.convertToDouble("3.14");
        System.out.println("convertToDouble(\"3.14\") = " + d);

        boolean b = Converter.convertToBool("true");
        System.out.println("convertToBool(\"true\") = " + b);

        // Case‑sensitive → exception
        try {
            Converter.convertToBool("True");
        } catch (ConvertCastException e) {
            System.out.println("convertToBool(\"True\") threw ConvertCastException: " + e.getMessage());
        }

        // Optional‑returning variants
        Optional<Integer> optInt = Converter.convertOptionalToInt("123");
        System.out.println("convertOptionalToInt(\"123\") = " + optInt);

        Optional<Integer> optBad = Converter.convertOptionalToInt("12.3");
        System.out.println("convertOptionalToInt(\"12.3\") = " + optBad); // empty

        // Generic convertTo / convertOptionalTo
        String s = Converter.convertTo("hello", String.class);
        System.out.println("convertTo(\"hello\", String.class) = " + s);

        Optional<Float> optFloat = Converter.convertOptionalTo("12.5", Float.class);
        System.out.println("convertOptionalTo(\"12.5\", Float.class) = " + optFloat);

        System.out.println();
    }

    // ---------- Lenient coercion ----------
    private static void demoLenient() {
        System.out.println("--- Lenient Conversion (coerce) ---");

        // Integer-like strings to integer types
        byte b = Converter.coerceToByte("100");
        System.out.println("coerceToByte(\"100\") = " + b);

        // Overflow → exception
        try {
            Converter.coerceToByte("128");
        } catch (CoerceCastException e) {
            System.out.println("coerceToByte(\"128\") threw CoerceCastException (overflow)");
        }

        // Fractional part → exception
        try {
            Converter.coerceToInt("12.5");
        } catch (CoerceCastException e) {
            System.out.println("coerceToInt(\"12.5\") threw CoerceCastException (fractional part)");
        }

        // Floating‑point widening/narrowing (may lose precision)
        float f = Converter.coerceToFloat("3.141592653589793");
        System.out.println("coerceToFloat(\"3.141592653589793\") = " + f);

        // BigInteger / BigDecimal support
        java.math.BigInteger bi = Converter.coerceTo("12345678901234567890", java.math.BigInteger.class);
        System.out.println("coerceTo(\"12345678901234567890\", BigInteger.class) = " + bi);

        // Optional variants
        Optional<Short> optShort = Converter.coerceOptionalToShort("30000");
        System.out.println("coerceOptionalToShort(\"30000\") = " + optShort);

        Optional<Byte> optOverflow = Converter.coerceOptionalToByte("300");
        System.out.println("coerceOptionalToByte(\"300\") (overflow) = " + optOverflow); // empty

        System.out.println();
    }

    // ---------- Interpretive conversion ----------
    private static void demoInterpretive() {
        System.out.println("--- Interpretive Conversion (interpret) ---");

        // Trimming (except String/Object)
        int trimmedInt = Converter.interpretToInt("  42  ");
        System.out.println("interpretToInt(\"  42  \") = " + trimmedInt);

        // Case‑insensitive boolean words
        boolean b1 = Converter.interpretToBool("True");
        System.out.println("interpretToBool(\"True\") = " + b1);
        boolean b2 = Converter.interpretToBool("FALSE");
        System.out.println("interpretToBool(\"FALSE\") = " + b2);

        // Single‑character boolean tokens (defaults: T/t/Y/y/1 → true, F/f/N/n/0 → false)
        boolean b3 = Converter.interpretToBool("y");
        System.out.println("interpretToBool(\"y\") = " + b3);
        boolean b4 = Converter.interpretToBool("0");
        System.out.println("interpretToBool(\"0\") = " + b4);

        // Invalid boolean string → exception
        try {
            Converter.interpretToBool("yes");
        } catch (InterpretCastException e) {
            System.out.println("interpretToBool(\"yes\") threw InterpretCastException");
        }

        // Float with truncation check (rejects if not exactly representable)
        float exactFloat = Converter.interpretToFloat("123.125");  // 123.125 is exactly representable
        System.out.println("interpretToFloat(\"123.125\") = " + exactFloat);

        // Float truncation → exception
        try {
            Converter.interpretToFloat("123.13324234234");
        } catch (InterpretCastException e) {
            System.out.println("interpretToFloat(\"123.13324234234\") threw InterpretCastException (truncation)");
        }

        // Double (parsed without truncation check in current implementation)
        double d = Converter.interpretToDouble("1.23456789e5");
        System.out.println("interpretToDouble(\"1.23456789e5\") = " + d);

        // Optional variant
        Optional<Float> optTrunc = Converter.interpretOptionalToFloat("3.1415926535");
        System.out.println("interpretOptionalToFloat(\"3.1415926535\") (truncation) = " + optTrunc); // empty

        System.out.println();
    }

    // ---------- Combined conversion ----------
    private static void demoCombined() {
        System.out.println("--- Combined Conversion (coerceOrInterpret) ---");

        // First attempts exact interpretation, falls back to lenient coercion
        // Example: a string that cannot be exactly represented as float will be coerced
        float coercedFloat = Converter.coerceOrInterpretToFloat("123.13324234234");
        System.out.println("coerceOrInterpretToFloat(\"123.13324234234\") = " + coercedFloat + " (coerced, precision lost)");

        // A string that is exact → interpreted successfully
        float exactFloat = Converter.coerceOrInterpretToFloat("123.125");
        System.out.println("coerceOrInterpretToFloat(\"123.125\") = " + exactFloat + " (interpreted exactly)");

        // Boolean with trimming and case insensitivity
        boolean combinedBool = Converter.coerceOrInterpretToBool(" True ");
        System.out.println("coerceOrInterpretToBool(\" True \") = " + combinedBool);

        // Invalid string → exception
        try {
            Converter.coerceOrInterpretToDouble("not a number");
        } catch (InterpretCastException e) {
            System.out.println("coerceOrInterpretToDouble(\"not a number\") threw InterpretCastException");
        }

        // Optional variant
        Optional<Float> opt = Converter.coerceOrInterpretOptionalToFloat("1.9999999");
        System.out.println("coerceOrInterpretOptionalToFloat(\"1.9999999\") = " + opt);

        System.out.println();
    }

    // ---------- Empty strings and null ----------
    private static void demoEmptyAndNull() {
        System.out.println("--- Empty / null handling ---");

        // Strict – empty string gives Optional.empty for non‑String/Object
        Optional<Integer> emptyInt = Converter.convertOptionalToInt("");
        System.out.println("convertOptionalToInt(\"\") = " + emptyInt);

        // Lenient – same
        Optional<Integer> emptyCoerce = Converter.coerceOptionalToInt("");
        System.out.println("coerceOptionalToInt(\"\") = " + emptyCoerce);

        // Interpretive – empty/blank after trimming gives empty
        Optional<Integer> emptyInterp = Converter.interpretOptionalToInt("   ");
        System.out.println("interpretOptionalToInt(\"   \") = " + emptyInterp);

        // But String / Object returns the original (even empty)
        String emptyStr = Converter.interpretTo("", String.class);
        System.out.println("interpretTo(\"\", String.class) = '\"" + emptyStr + "\"'");

        // Null source → NullPointerException
        try {
            Converter.convertToInt(null);
        } catch (NullPointerException e) {
            System.out.println("convertToInt(null) threw NullPointerException: " + e.getMessage());
        }

        System.out.println();
    }

    // ---------- Enum support ----------
    private static void demoEnumSupport() {
        System.out.println("--- Enum support ---");

        // Strict (case‑sensitive)
        Color c1 = Converter.convertTo("RED", Color.class);
        System.out.println("convertTo(\"RED\", Color.class) = " + c1);

        try {
            Converter.convertTo("red", Color.class);
        } catch (ConvertCastException e) {
            System.out.println("convertTo(\"red\", Color.class) threw ConvertCastException (case‑sensitive)");
        }

        // Interpretive (case‑insensitive)
        Color c2 = Converter.interpretTo("green", Color.class);
        System.out.println("interpretTo(\"green\", Color.class) = " + c2);

        Color c3 = Converter.interpretTo("BLUE", Color.class);
        System.out.println("interpretTo(\"BLUE\", Color.class) = " + c3);

        // Combined also supports enum
        Color c4 = Converter.coerceOrInterpretTo("Red", Color.class);
        System.out.println("coerceOrInterpretTo(\"Red\", Color.class) = " + c4);

        // Unknown enum constant → empty / exception
        Optional<Color> unknown = Converter.interpretOptionalTo("PURPLE", Color.class);
        System.out.println("interpretOptionalTo(\"PURPLE\", Color.class) = " + unknown);

        System.out.println();
    }
}