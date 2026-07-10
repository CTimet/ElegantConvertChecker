package io.github.ctimetbukii.elegantconvertchecker;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

public class ConvertChecker {
    /**
     * <p>Checks if the given source string can be strictly converted to the specified target type.</p>
     *
     * <p><b>Examples for primitive/wrapper types:</b></p>
     * <ul>
     *   <li>{@code isConvertible("123", Integer.class)} returns {@code true}.</li>
     *   <li>{@code isConvertible("123", Float.class)} returns {@code true}.</li>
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

        //enum
        if (targetType.isEnum()) {
            if (targetType == Enum.class) {
                return false;
            }
            // iterator match
            for (Object constant : targetType.getEnumConstants()) {
                if (((Enum<?>) constant).name().equals(source)) {
                    return true;
                }
            }
            return false;
        }

        // bool
        if (targetType == Boolean.class || targetType == boolean.class) {
            return "true".equals(source) || "false".equals(source);
        }

        // str
        if (targetType == Character.class || targetType == char.class) {
            return source.length() == 1;
        }

        // byte, short, int, long
        if (targetType == Byte.class || targetType == byte.class) {
            try {
                Byte.parseByte(source);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (targetType == Short.class || targetType == short.class) {
            try {
                Short.parseShort(source);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (targetType == Integer.class || targetType == int.class) {
            try {
                Integer.parseInt(source);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (targetType == Long.class || targetType == long.class) {
            try {
                Long.parseLong(source);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        if (targetType == Float.class || targetType == float.class) {
            try {
                float f = Float.parseFloat(source);
                // avoid truncation
                BigDecimal sourceValue = new BigDecimal(source);
                BigDecimal floatValue = new BigDecimal(Float.toString(f));
                return sourceValue.compareTo(floatValue) == 0;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (targetType == Double.class || targetType == double.class) {
            try {
                Double.parseDouble(source);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        // else false
        return false;
    }

    /**
     * Equals to {@code isConvertible(source, Byte.class)}. See {@link  #isConvertible(String, Class)}
     */
    public static boolean isConvertibleToByte(String source) {
        return isConvertible(source, Byte.class);
    }

    /**
     * Equals to {@code isConvertible(source, Short.class)}. See {@link #isConvertible(String, Class)}
     */
    public static boolean isConvertibleToShort(String source) {
        return isConvertible(source, Short.class);
    }

    /**
     * Equals to {@code isConvertible(source, Integer.class)}. See {@link #isConvertible(String, Class)}
     */
    public static boolean isConvertibleToInt(String source) {
        return isConvertible(source, Integer.class);
    }

    /**
     * Equals to {@code isConvertible(source, Long.class)}. See {@link #isConvertible(String, Class)}
     */
    public static boolean isConvertibleToLong(String source) {
        return isConvertible(source, Long.class);
    }

    /**
     * Equals to {@code isConvertible(source, Float.class)}. See {@link #isConvertible(String, Class)}
     */
    public static boolean isConvertibleToFloat(String source) {
        return isConvertible(source, Float.class);
    }

    /**
     * Equals to {@code isConvertible(source, Double.class)}. See {@link #isConvertible(String, Class)}
     */
    public static boolean isConvertibleToDouble(String source) {
        return isConvertible(source, Double.class);
    }

    /**
     * Equals to {@code isConvertible(source, Character.class)}. See {@link #isConvertible(String, Class)}
     */
    public static boolean isConvertibleToChar(String source) {
        return isConvertible(source, Character.class);
    }

    /**
     * Equals to {@code isConvertible(source, Boolean.class)}. See {@link #isConvertible(String, Class)}
     */
    public static boolean isConvertibleToBool(String source) {
        return isConvertible(source, Boolean.class);
    }

    /**
     * Determines whether the given source string can be coerced to the specified target type.
     * <p>
     * Examples:
     * <ul>
     * <li>{@code isCoercible("123", Integer.class)} → {@code true}</li>
     * <li>{@code isCoercible("123.12", Float.class)} → {@code true}</li>
     * <li>{@code isCoercible("123.13324234234", Double.class)} → {@code true}</li>
     * <li>{@code isCoercible("123.13324234234", Float.class)} → {@code true}</li>
     * <li>{@code isCoercible("true", Boolean.class)} → {@code true}</li>
     * <li>{@code isCoercible("True", Boolean.class)} → {@code false} (case-sensitive, as Java boolean literals are lowercase)</li>
     * </ul>
     * Special cases:
     * <ul>
     * <li>{@code isCoercible("anything here", String.class} always return {@code true}</li>
     * <li>{@code isCoercible("anything here", Object.class} always return {@code true}</li>
     * <li>{@code isCoercible("anything here", Enum.class)} always return {@code false}</li>
     * </ul>
     * @param source the original string to be checked for coercibility
     * @param targetType the target type to coerce the source into
     * @return {@code true} if the source can be coerced to {@code targetType}; {@code false} otherwise
     */
    public static boolean isCoercible(String source, Class<?> targetType) {
        if (source == null || targetType == null) {
            return false;
        }

        // str always true
        if (targetType == String.class) {
            return true;
        }

        if (targetType == Object.class) {
            return true;
        }

        if (targetType == Enum.class) {
            return false;
        }

        // bool type
        if (targetType == boolean.class || targetType == Boolean.class) {
            return "true".equals(source) || "false".equals(source);
        }

        // str
        if (targetType == char.class || targetType == Character.class) {
            return source.length() == 1;
        }

        // byte, short, int, long
        if (targetType == byte.class || targetType == Byte.class) {
            try {
                Byte.parseByte(source);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (targetType == short.class || targetType == Short.class) {
            try {
                Short.parseShort(source);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (targetType == int.class || targetType == Integer.class) {
            try {
                Integer.parseInt(source);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (targetType == long.class || targetType == Long.class) {
            try {
                Long.parseLong(source);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        // float, double
        if (targetType == float.class || targetType == Float.class) {
            try {
                Float.parseFloat(source);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (targetType == double.class || targetType == Double.class) {
            try {
                Double.parseDouble(source);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        //enum
        if (targetType.isEnum()) {
            // iterator match
            for (Object constant : targetType.getEnumConstants()) {
                if (((Enum<?>) constant).name().equals(source)) {
                    return true;
                }
            }
            return false;
        }

        // not support types
        return false;
    }


    /**
     * Equals to {@code isCoercible(source, Byte.class)}. See {@link  #isCoercible(String, Class)}
     */
    public static boolean isCoercibleToByte(String source) {
        return isCoercible(source, Byte.class);
    }

    /**
     * Equals to {@code isCoercible(source, Short.class)}. See {@link #isCoercible(String, Class)}
     */
    public static boolean isCoercibleToShort(String source) {
        return isCoercible(source, Short.class);
    }

    /**
     * Equals to {@code isCoercible(source, Integer.class)}. See {@link #isCoercible(String, Class)}
     */
    public static boolean isCoercibleToInt(String source) {
        return isCoercible(source, Integer.class);
    }

    /**
     * Equals to {@code isCoercible(source, Long.class)}. See {@link #isCoercible(String, Class)}
     */
    public static boolean isCoercibleToLong(String source) {
        return isCoercible(source, Long.class);
    }

    /**
     * Equals to {@code isCoercible(source, Float.class)}. See {@link #isCoercible(String, Class)}
     */
    public static boolean isCoercibleToFloat(String source) {
        return isCoercible(source, Float.class);
    }

    /**
     * Equals to {@code isCoercible(source, Double.class)}. See {@link #isCoercible(String, Class)}
     */
    public static boolean isCoercibleToDouble(String source) {
        return isCoercible(source, Double.class);
    }

    /**
     * Equals to {@code isCoercible(source, Character.class)}. See {@link #isCoercible(String, Class)}
     */
    public static boolean isCoercibleToChar(String source) {
        return isCoercible(source, Character.class);
    }

    /**
     * Equals to {@code isCoercible(source, Boolean.class)}. See {@link #isCoercible(String, Class)}
     */
    public static boolean isCoercibleToBool(String source) {
        return isCoercible(source, Boolean.class);
    }

    // legal single bool char
    private static final Set<String> TRUE_INTERPRETABLE_STRS = new HashSet<>();
    private static final Set<String> FALSE_INTERPRETABLE_STRS = new HashSet<>();

    static {
        TRUE_INTERPRETABLE_STRS.add("T"); TRUE_INTERPRETABLE_STRS.add("t");
        TRUE_INTERPRETABLE_STRS.add("Y"); TRUE_INTERPRETABLE_STRS.add("y");
        TRUE_INTERPRETABLE_STRS.add("1");

        FALSE_INTERPRETABLE_STRS.add("F"); FALSE_INTERPRETABLE_STRS.add("f");
        FALSE_INTERPRETABLE_STRS.add("N"); FALSE_INTERPRETABLE_STRS.add("n");
        FALSE_INTERPRETABLE_STRS.add("0");
    }

    /**
     * Get {@code Set<Character> TRUE_INTERPRETABLE_STRS} —— The collection of strings recognized as {@code true}.
     */
    public static Set<String> getTrueInterpretableStrs() {
        return TRUE_INTERPRETABLE_STRS;
    }

    /**
     * Get {@code Set<Character> FALSE_INTERPRETABLE_STRS} —— The collection of strings recognized as {@code false}.
     */
    public static Set<String> getFalseInterpretableStrs() {
        return FALSE_INTERPRETABLE_STRS;
    }


    /**
     * Determines whether the specified string can be interpreted as the given target type.
     * <p>
     * Examples:
     * <ul>
     *   <li>{@code isInterpretable("123", Integer.class)} returns {@code true}.
     *   <li>{@code isInterpretable("123.12", Float.class)} returns {@code true}.
     *   <li>{@code isInterpretable("123.13324234234", Double.class)} returns {@code true}.
     *   <li>{@code isInterpretable("123.13324234234", Float.class)} returns {@code false} due to truncation.
     *   <li>{@code isInterpretable("true", Boolean.class)} returns {@code true}.
     *   <li>{@code isInterpretable("True", Boolean.class)} returns {@code true} (case-insensitive).
     *   <li>{@code isInterpretable("T", Boolean.class)} and {@code isInterpretable("t", Boolean.class)}
     *       return {@code true}, as do {@code "y"}, {@code "Y"}, and {@code "1"}.
     * </ul>
     * <p>
     * For {@code Boolean} and {@code boolean} targets, the following lenient parsing rules apply:
     * <ul>
     *   <li>Single-character strings: All strings contained in {@link #getTrueInterpretableStrs()}
     *              are interpreted as {@code true}, which contains {@code 'T'}, {@code 't'}, {@code 'Y'},
     *               {@code 'y'} and {@code '1'} in default;<br/>
     *               All strings contained in {@link #getFalseInterpretableStrs()} are interpreted as {@code false},
     *               which contains {@code 'F'}, {@code 'f'}, {@code 'N'}, {@code 'n'}, and
     *                   {@code '0'} in default.</li>
     *   <li>Multi-character strings: case-insensitive comparison with {@code "true"} and {@code "false"}.</li>
     * </ul>
     * For enum cases, the following rules apply:
     * <ul>
     *     <li>{@code isInterpretable("anything here", Enum.class)} always return {@code false}</li>
     *     <li>Supposing we have an enum {@code TestEnum} defining a constant {@code Enum1}, The following {@code source}s will return true when targetType is {@code TestEnum.class}:
     *     {@code "Enum1"}, {@code "ENUM1"}, and anything based on "Enum1" ignoring cases.</li>
     * </ul>
     *
     * @param source     the input string to be converted, any leading and trailing whitespace will be removed before check.
     * @param targetType the target type to convert to (supports both wrapper classes and their primitive
     *                   counterparts, e.g., {@code Boolean.class} and {@code boolean.class})
     * @return {@code true} if the source string can be successfully interpreted as the target type,
     *         {@code false} otherwise
     */
    public static boolean isInterpretable(String source, Class<?> targetType) {
        // null check
        if (source == null || targetType == null) {
            return false;
        }

        if (targetType.equals(Enum.class)) {
            return false;
        }

        if (targetType.equals(Object.class)) {
            return true;
        }

        // trim
        String trimmed = source.trim();
        if (trimmed.isEmpty()) {
            return false;
        }

        try {
            // int
            if (targetType == Integer.class || targetType == Integer.TYPE) {
                Integer.parseInt(trimmed);
                return true;
            }

            // double, float
            if (targetType == Double.class || targetType == Double.TYPE) {
                Double.parseDouble(trimmed);
                return true;
            }

            if (targetType == Float.class || targetType == Float.TYPE) {
                //check whether truncated
                String fValStr = String.valueOf(Float.parseFloat(trimmed));
                return fValStr.length() == trimmed.length();
            }

            // bool, ease match
            if (targetType == Boolean.class || targetType == Boolean.TYPE) {
                // specific strs
                if (TRUE_INTERPRETABLE_STRS.contains(trimmed) || FALSE_INTERPRETABLE_STRS.contains(trimmed)) {
                    return true;
                }

                return trimmed.equalsIgnoreCase("true") || trimmed.equalsIgnoreCase("false");
            }

            //enum
            if (targetType.isEnum()) {
                // iterator match ignore cases
                for (Object constant : targetType.getEnumConstants()) {
                    if (((Enum<?>) constant).name().equalsIgnoreCase(trimmed)) {
                        return true;
                    }
                }
                return false;
            }

            // str
            return targetType == String.class;

            // not supported types, false

        } catch (NumberFormatException e) {
            // uninterpretable
            return false;
        }
    }


    /**
     * Equals to {@code isInterpretable(source, Byte.class)}. See {@link  #isInterpretable(String, Class)}
     */
    public static boolean isInterpretableToByte(String source) {
        return isInterpretable(source, Byte.class);
    }

    /**
     * Equals to {@code isInterpretable(source, Short.class)}. See {@link #isInterpretable(String, Class)}
     */
    public static boolean isInterpretableToShort(String source) {
        return isInterpretable(source, Short.class);
    }

    /**
     * Equals to {@code isInterpretable(source, Integer.class)}. See {@link #isInterpretable(String, Class)}
     */
    public static boolean isInterpretableToInt(String source) {
        return isInterpretable(source, Integer.class);
    }

    /**
     * Equals to {@code isInterpretable(source, Long.class)}. See {@link #isInterpretable(String, Class)}
     */
    public static boolean isInterpretableToLong(String source) {
        return isInterpretable(source, Long.class);
    }

    /**
     * Equals to {@code isInterpretable(source, Float.class)}. See {@link #isInterpretable(String, Class)}
     */
    public static boolean isInterpretableToFloat(String source) {
        return isInterpretable(source, Float.class);
    }

    /**
     * Equals to {@code isInterpretable(source, Double.class)}. See {@link #isInterpretable(String, Class)}
     */
    public static boolean isInterpretableToDouble(String source) {
        return isInterpretable(source, Double.class);
    }

    /**
     * Equals to {@code isInterpretable(source, Character.class)}. See {@link #isInterpretable(String, Class)}
     */
    public static boolean isInterpretableToChar(String source) {
        return isInterpretable(source, Character.class);
    }

    /**
     * Equals to {@code isInterpretable(source, Boolean.class)}. See {@link #isInterpretable(String, Class)}
     */
    public static boolean isInterpretableToBool(String source) {
        return isInterpretable(source, Boolean.class);
    }

    /**
     * Determines whether the given string can be coerced or interpreted as the specified target type.
     * <p>
     * This method combines the acceptance criteria of two internal strategies:
     * <ul>
     *   <li><b>Interpretable</b>: the string can be parsed exactly into the target type without loss of precision
     *       (e.g., for floating-point types, no truncation).</li>
     *   <li><b>Coercible</b>: the string can be forcibly converted to the target type, allowing loss of precision
     *       (e.g., a double with many decimals may be truncated when converted to float).</li>
     * </ul>
     * The method returns {@code true} if either strategy accepts the input.
     * </p>
     * <p>
     * Examples:
     * <ul>
     *   <li>{@code isCoercibleWithInterpretable("123.13324234234", Float.class)} returns {@code true}
     *       because even though precision is lost when converting to float, the coercion succeeds.</li>
     *   <li>{@code isCoercibleWithInterpretable("True", Boolean.class)} returns {@code true}
     *       (case-insensitive match).</li>
     *   <li>For {@code Boolean} and {@code boolean} targets, single-character strings such as
     *       {@code "T"}, {@code "t"}, {@code "Y"}, {@code "y"}, and {@code "1"} are interpreted as {@code true},
     *       while {@code "F"}, {@code "f"}, {@code "N"}, {@code "n"}, and {@code "0"} are interpreted as
     *       {@code false}. Multi-character strings are compared case-insensitively with {@code "true"}
     *       and {@code "false"}.</li>
     *   <li>For numeric types ({@code Integer}, {@code Double}, {@code Float}, and their primitive counterparts),
     *       the method uses the corresponding {@code parseXXX} methods. For {@code Float}, coercion allows
     *       truncation; for others, both strategies are equivalent.</li>
     * </ul>
     *
     * @param source     the input string to be converted (must not be {@code null})
     * @param targetType the target type to convert to (supports wrapper classes and primitive types,
     *                   e.g., {@code Boolean.class}, {@code boolean.class}, {@code Float.class},
     *                   {@code float.class}, etc.)
     * @return {@code true} if the source string can be successfully coerced or interpreted as the target type,
     *         {@code false} otherwise
     */
    public static boolean isCoercibleWithInterpretable(String source, Class<?> targetType) {
        return isCoercible(source, targetType) || isInterpretable(source, targetType);
    }


    /**
     * Equals to {@code isCoercibleWithInterpretable(source, Byte.class)}. See {@link  #isCoercibleWithInterpretable(String, Class)}
     */
    public static boolean isCoercibleWithInterpretableToByte(String source) {
        return isCoercibleWithInterpretable(source, Byte.class);
    }

    /**
     * Equals to {@code isCoercibleWithInterpretable(source, Short.class)}. See {@link #isCoercibleWithInterpretable(String, Class)}
     */
    public static boolean isCoercibleWithInterpretableToShort(String source) {
        return isCoercibleWithInterpretable(source, Short.class);
    }

    /**
     * Equals to {@code isCoercibleWithInterpretable(source, Integer.class)}. See {@link #isCoercibleWithInterpretable(String, Class)}
     */
    public static boolean isCoercibleWithInterpretableToInt(String source) {
        return isCoercibleWithInterpretable(source, Integer.class);
    }

    /**
     * Equals to {@code isCoercibleWithInterpretable(source, Long.class)}. See {@link #isCoercibleWithInterpretable(String, Class)}
     */
    public static boolean isCoercibleWithInterpretableToLong(String source) {
        return isCoercibleWithInterpretable(source, Long.class);
    }

    /**
     * Equals to {@code isCoercibleWithInterpretable(source, Float.class)}. See {@link #isCoercibleWithInterpretable(String, Class)}
     */
    public static boolean isCoercibleWithInterpretableToFloat(String source) {
        return isCoercibleWithInterpretable(source, Float.class);
    }

    /**
     * Equals to {@code isCoercibleWithInterpretable(source, Double.class)}. See {@link #isCoercibleWithInterpretable(String, Class)}
     */
    public static boolean isCoercibleWithInterpretableToDouble(String source) {
        return isCoercibleWithInterpretable(source, Double.class);
    }

    /**
     * Equals to {@code isCoercibleWithInterpretable(source, Character.class)}. See {@link #isCoercibleWithInterpretable(String, Class)}
     */
    public static boolean isCoercibleWithInterpretableToChar(String source) {
        return isCoercibleWithInterpretable(source, Character.class);
    }

    /**
     * Equals to {@code isCoercibleWithInterpretable(source, Boolean.class)}. See {@link #isCoercibleWithInterpretable(String, Class)}
     */
    public static boolean isCoercibleWithInterpretableToBool(String source) {
        return isCoercibleWithInterpretable(source, Boolean.class);
    }
}
