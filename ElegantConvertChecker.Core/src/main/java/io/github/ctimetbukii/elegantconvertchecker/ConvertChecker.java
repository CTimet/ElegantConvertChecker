package io.github.ctimetbukii.elegantconvertchecker;

public class ConvertChecker {
    /**
     * <p>Checks if the given source string can be strictly converted to the specified target type.</p>
     *
     * <p><b>Examples for primitive/wrapper types:</b></p>
     * <ul>
     *   <li>{@code isConvertible("123", Integer.class)} returns {@code true}.</li>
     *   <li>{@code isConvertible("123.12", Float.class)} returns {@code true}.</li>
     *   <li>{@code isConvertible("123.13324234234", Double.class)} returns {@code true}.</li>
     *   <li>{@code isConvertible("123.13324234234", Float.class)} returns {@code false} due to precision loss (truncation).</li>
     *   <li>{@code isConvertible("true", Boolean.class)} returns {@code true}.</li>
     *   <li>{@code isConvertible("True", Boolean.class)} returns {@code false} because this method enforces strict Java literal syntax
     *       (only lowercase {@code "true"} and {@code "false"} are accepted).</li>
     * </ul>
     *
     * <p><b>Examples for enum types:</b></p>
     * Suppose we have an enum {@code TestEnum} defining a constant {@code Enum1}:
     * <ul>
     *   <li>{@code isConvertible("Enum1", TestEnum.class)} returns {@code true}.</li>
     *   <li>{@code isConvertible("ENUM1", TestEnum.class)} returns {@code false} (case-sensitive match).</li>
     * </ul>
     *
     * <p><b>Rules for supertypes:</b></p>
     * <ul>
     *   <li><b>{@link Object}.class:</b> Always allowed. Since every class is a subtype of {@code Object},
     *       {@code isConvertible("any string here", Object.class)} always returns {@code true}.</li>
     *   <li><b>{@link Enum}.class:</b> Explicitly returns {@code false}. For example,
     *       {@code isConvertible("Enum1", Enum.class)} returns {@code false}, because the method cannot determine
     *       the concrete enum subclass (e.g., {@code TestEnum.class}) at runtime to verify the constant.</li>
     *   <li><b>Other abstract classes or interfaces:</b> Not supported (they follow the same restrictive rule as {@code Enum}).</li>
     * </ul>
     *
     * <p><b>Special case for String:</b></p>
     * If the target type is {@link String}.class, the conversion is always trivial:
     * {@code isConvertible("  anything here  ", String.class)} always returns {@code true}.
     *
     * @param source     the original input string (must not be {@code null}).
     * @param targetType the desired class type to convert to.
     * @return {@code true} if the {@code source} can be converted into {@code targetType} without data loss
     *         or semantic ambiguity; {@code false} otherwise.
     * @throws IllegalArgumentException when targetType is null.
     */
    public static boolean isConvertible(String source, Class<?> targetType) {
        if (source == null) {
            return false;
        }

        if (targetType == null) {
            throw new IllegalArgumentException("(#isConvertible) targetType CANNOT be null!");
        }

        if (targetType == String.class || targetType == Object.class) {
            return true;
        }

        //Enum cases
        if (targetType.isEnum()) {
            if (targetType == Enum.class) {
                return false;
            }

            try {
                @SuppressWarnings("unchecked")
                Class<? extends Enum<?>> enumType = (Class<? extends Enum<?>>) targetType;
                Enum.valueOf(enumType, source);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
    }

    /**
     * <p>Check if the source can be coercible to the targetType. For example:</p>
     * <code>isCoercible("123", Integer.class)</code> returns true. <br/>
     * <code>isCoercible("123.12", Float.class)</code> returns true. <br/>
     * <code>isCoercible("123.13324234234", Double.class)</code> returns true. <br/>
     * <code>isCoercible("123.13324234234", Float.class)</code> returns true. <br/>
     * <code>isCoercible("true", Boolean.class)</code> returns true.<br/>
     * <code>isCoercible("True", Boolean.class)</code> returns false because we do not use 'True' in Java code.
     * 
     * @param source original str.
     * @param targetType target convert type
     * @return boolean
     */
    public static boolean isCoercible(String source, Class<?> targetType) {
        return false;
    }

    /**
     * <p>Check if the source can be interpreted to the targetType. For example:</p>
     * <code>isInterpretable("123", Integer.class)</code> returns true. <br/>
     * <code>isInterpretable("123.12", Float.class)</code> returns true. <br/>
     * <code>isInterpretable("123.13324234234", Double.class)</code> returns true. <br/>
     * <code>isInterpretable("123.13324234234", Float.class)</code> returns false because of truncation. <br/>
     * <code>isInterpretable("true", Boolean.class)</code> returns true.<br/>
     * <code>isInterpretable("True", Boolean.class)</code> returns true because 'True' can be seen as 'true'. <br/>
     * <code>isInterpretable("T", Boolean.class), isInterpretable("t", Boolean.class), isInterpretable("y", Boolean.class) ....</code> 
     * returns true because 'T', 't', 'y', 'Y', '1' can be seen as 'true', while the 'F', 'f', 'n', 'N', '0' can be seen as 'false'.
     * 
     * @param source original str.
     * @param targetType target convert type
     * @return boolean
     */
    public static boolean isInterpretable(String source, Class<?> targetType) {
        return false;
    }

    /**
     * <p>Combining the inputs acceptable to method A and method B. For example: </p>
     * <code>isCoercibleWithInterpretable("123.13324234234", Float.class)</code> returns true. <br/>
     * <code>isCoercibleWithInterpretable("True", Boolean.class)</code> returns true because 'True' can be seen as 'true'. <br/>
     * <code>isCoercibleWithInterpretable("T", Boolean.class), isInterpretable("t", Boolean.class), isInterpretable("y", Boolean.class) ....</code>
     * returns true because 'T', 't', 'y', 'Y', '1' can be seen as 'true', while the 'F', 'f', 'n', '0' can be seen as 'false'.
     *
     * @param source original str.
     * @param targetType target convert type
     * @return boolean
     */
    public static boolean isCoercibleWithInterpretable(String source, Class<?> targetType) {
        return isCoercible(source, targetType) || isInterpretable(source, targetType);
    }
}
