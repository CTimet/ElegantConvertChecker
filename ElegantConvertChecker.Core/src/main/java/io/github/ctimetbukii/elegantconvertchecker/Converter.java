package io.github.ctimetbukii.elegantconvertchecker;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Optional;

/**
 * A collection of static utility methods for converting strings to various Java types
 * with different conversion strategies.
 * <p>
 * The converter supports <b>four conversion strategies</b>, each available in an
 * exception‑throwing variant and an {@link Optional}‑returning variant. Convenience
 * methods for primitive types (e.g., {@code convertToInt}, {@code coerceToFloat}) are
 * also provided.
 *
 * <h3>Conversion Strategies</h3>
 * <ul>
 *   <li><b>Strict (convert)</b> – The source string is used as‑is (no whitespace
 *       trimming). Only the exact literals {@code "true"} and {@code "false"}
 *       (case‑sensitive) are accepted for booleans; any other string is considered
 *       invalid. Numeric values must be parsable by the corresponding wrapper class
 *       without overflow. On failure, a {@link ConvertCastException} is thrown or
 *       {@link Optional#empty()} is returned.</li>
 *   <li><b>Lenient (coerce)</b> – The source string is used as‑is (no trimming).
 *       Uses {@link BigDecimal} as an intermediate to perform widening/narrowing
 *       numeric conversions. Integer‑like strings can be coerced to integer types
 *       (overflow or fractional part causes failure). For booleans, only the exact
 *       literals {@code "true"} and {@code "false"} (case‑sensitive) are valid;
 *       any other string (including {@code "True"} or {@code "yes"}) results in
 *       failure. On failure, a {@link CoerceCastException} is thrown or
 *       {@link Optional#empty()} is returned.</li>
 *   <li><b>Interpretive (interpret)</b> – Trims leading and trailing whitespace from
 *       the source string before conversion, except when the target type is
 *       {@code String} or {@code Object} (the original string is returned unchanged).
 *       Booleans support case‑insensitive full words ({@code "true"},
 *       {@code "false"}) and configurable single‑character tokens (defaults:
 *       {@code T/t/Y/y/1} for true, {@code F/f/N/n/0} for false). Floating‑point
 *       conversions are only accepted if the value can be represented <b>exactly</b>
 *       in the target type (no truncation for only decimal, some big integer are passed). On failure, an
 *       {@link InterpretCastException} is thrown or {@link Optional#empty()} is
 *       returned.</li>
 *   <li><b>Combined (coerceOrInterpret)</b> – First applies interpretive rules
 *       (including trimming for most types). If interpretation fails, falls back to
 *       lenient coercion (no trimming). This offers maximum flexibility: exact
 *       values are preferred, but truncation is tolerated as a last resort.
 *       On failure, an {@link InterpretCastException} is thrown or
 *       {@link Optional#empty()} is returned.</li>
 * </ul>
 *
 * <h3>Supported Target Types</h3>
 * Type support varies slightly by strategy, but generally includes:
 * <ul>
 *   <li>{@code String} / {@code Object}</li>
 *   <li>{@code boolean / Boolean}</li>
 *   <li>{@code char / Character}</li>
 *   <li>{@code byte / Byte}, {@code short / Short}, {@code int / Integer}, {@code long / Long}</li>
 *   <li>{@code float / Float}, {@code double / Double}</li>
 *   <li>{@link BigInteger}, {@link BigDecimal} (coercion only)</li>
 *   <li>Any {@code Enum} subtype (interpretive/combined strategies support
 *       case‑insensitive matching)</li>
 * </ul>
 *
 * <h3>Null and Empty Handling</h3>
 * All methods throw {@link NullPointerException} if {@code source} or
 * {@code targetType} is {@code null}. An empty source string {@code ""}:
 * <ul>
 *   <li>For <b>strict</b> and <b>lenient</b> strategies: results in an empty
 *       {@code Optional} unless the target type is {@code String} or
 *       {@code Object} (the empty string is returned as‑is).</li>
 *   <li>For <b>interpretive</b> strategy: an empty or blank source (after trimming)
 *       results in an empty {@code Optional}, except when the target type is
 *       {@code String} or {@code Object} (the original source, without trimming, is
 *       returned).</li>
 *   <li>For <b>combined</b> strategy: follows the rules of the interpretive step
 *       first; if that step fails, the lenient fallback is attempted (which may
 *       return an empty {@code Optional} for empty sources).</li>
 * </ul>
 *
 * <h3>Examples</h3>
 * <pre>{@code
 * // Strict
 * int i = Converter.convertToInt("42");
 * Optional<Boolean> b = Converter.convertOptionalToBool("true");
 * // "True" -> ConvertCastException
 *
 * // Lenient (may lose precision)
 * float f = Converter.coerceToFloat("3.1415926535");
 * Optional<Byte> ob = Converter.coerceOptionalToByte("128"); // overflow -> empty
 *
 * // Interpretive (whitespace trimmed, except String/Object)
 * boolean flag = Converter.interpretToBool(" Yes ");  // true
 * String s  = Converter.interpretTo(" hello ", String.class); // " hello " (not trimmed!)
 *
 * // Combined: exact first, then lenient
 * double d = Converter.coerceOrInterpretToDouble("1.23e5");
 * }</pre>
 *
 * @see ConvertChecker
 * @see ConvertCastException
 * @see CoerceCastException
 * @see InterpretCastException
 */
public class Converter {
    /**
     * Converts the given source string to the specified target type in a strict manner.
     * <p>
     * This method performs a strict conversion, meaning the source string must exactly match
     * the expected format of the target type. If the conversion fails, a
     * {@code ConvertCastException} is thrown.
     * <p>
     * Examples:
     * <ul>
     *   <li>{@code convertTo("123", Integer.class)} → {@code 123}</li>
     *   <li>{@code convertTo("123", Float.class)} → {@code 123}</li>
     *   <li>{@code convertTo("true", Boolean.class)} → {@code true}</li>
     *   <li>{@code convertTo("True", Boolean.class)} → {@code ConvertCastException} due to mismatched format</li>
     * </ul>
     *
     * @param source     the source string to be converted; leading and trailing whitespace
     *                   will affect conversion result.
     * @param targetType the target type class to convert the source into
     * @param <T>        the target type
     * @return the converted result of type {@code T}
     * @throws ConvertCastException if the conversion fails due to mismatched format or type
     */
    public static <T> T convertTo(String source, Class<T> targetType) throws ConvertCastException {
        Optional<T> convertR = convertOptionalTo(source, targetType);
        if (convertR.isPresent()) {
            return convertR.get();
        }

        throw new ConvertCastException(String.format("Str source '%s' convertTo target type '%s' failed.", source, targetType.getName()));
    }

    /**
     * Attempts to convert the given source string to the specified target type in a
     * strict manner, wrapping the result in an {@link Optional}.
     * <p>
     * A strict conversion requires the source string to exactly match the expected
     * format of the target type. If the string does not conform, or the conversion
     * cannot be performed without ambiguity, an empty {@code Optional} is returned.
     * <p>
     * <b>Conversion rules by target type:</b>
     * <ul>
     *   <li>{@code String} / {@code Object} – the source is returned unchanged.</li>
     *   <li>{@code Boolean} / {@code boolean} – only the exact literals {@code "true"} and {@code "false"}
     *       (case‑sensitive) are accepted for booleans; any other string is considered
     *       invalid. </li>
     *   <li>{@code Character} / {@code char} – uses the first character of the
     *       source string.</li>
     *   <li>Integer types ({@code Byte}, {@code Short}, {@code Integer}, {@code Long}
     *       and their primitives) – parsed via the corresponding {@code parseXxx}
     *       method; any format or range error results in an empty {@code Optional}.</li>
     *   <li>Floating‑point types ({@code Float}, {@code Double} and their primitives) –
     *       parsed via {@code Float.valueOf} / {@code Double.valueOf}; format errors
     *       return an empty {@code Optional}.</li>
     *   <li>Enum types – the source must exactly match the {@link Enum#name() name}
     *       of a constant (case‑sensitive). If no constant matches, an empty
     *       {@code Optional} is returned.</li>
     *   <li>Empty source {@code ""} will result in an empty {@code Optional} unless
     *       targetType is {@code String.class} or {@code Object.class}.</li>
     *   <li>Any other target type – unsupported, always returns
     *       {@link Optional#empty()}.</li>
     * </ul>
     *
     * <b>Examples:</b>
     * <pre>{@code
     * convertToOptional("123", Integer.class)        → Optional[123]
     * convertToOptional("123", Float.class)          → Optional[123.0f]
     * convertToOptional("true", Boolean.class)       → Optional[true]
     * convertToOptional("True", Boolean.class)       → Optional.empty()
     * convertToOptional("Enum1", TestEnum.class)     → Optional[TestEnum.Enum1]
     * convertToOptional("ENUM1", TestEnum.class)     → Optional.empty()
     * convertToOptional("abc", Integer.class)        → Optional.empty()
     * }</pre>
     *
     * @param <T>        the target type
     * @param source     the source string to be converted; must not be {@code null}; leading and trailing whitespace
     *                   will affect conversion result.
     * @param targetType the class of the target type (accepts both wrapper classes and
     *                   primitive types, e.g., {@code Boolean.class} and
     *                   {@code boolean.class}); must not be {@code null}
     * @return an {@code Optional} containing the strictly converted value, or
     *         {@link Optional#empty()} if the conversion is not possible
     * @throws NullPointerException if {@code source} or {@code targetType} is
     *                                  {@code null}
     * @see #convertTo(String, Class)
     */
    public static <T> Optional<T> convertOptionalTo(String source, Class<T> targetType) {
        if (source == null) {
            throw new NullPointerException("source must not be null");
        }

        if (targetType == null) {
            throw new NullPointerException("targetType must not be null");
        }

        //if targetType is String
        if (targetType == String.class) {
            return Optional.of((T) source);
        }

        if (targetType == Object.class) {
            return Optional.of((T) source);
        }

        //else if source is empty, here returns Optional.empty().
        if (source.isEmpty()) {
            return Optional.empty();
        }

        Object result = null;
        try {
            if (targetType.isEnum()) {
                for (Object constant : targetType.getEnumConstants()) {
                    if (((Enum<?>) constant).name().equals(source)) {
                        result = constant;
                        break;
                    }
                }
                if (result == null) {
                    return Optional.empty();
                }
            } else if (targetType == Boolean.class || targetType == boolean.class) {
                if ("true".equals(source)) {
                    result = true;
                } else if ("false".equals(source)) {
                    result = false;
                } else {
                    return Optional.empty();
                }
            } else if (targetType == Character.class || targetType == char.class) {
                result = source.charAt(0);
            } else if (targetType == Byte.class || targetType == byte.class) {
                result = Byte.parseByte(source);
            } else if (targetType == Short.class || targetType == short.class) {
                result = Short.parseShort(source);
            } else if (targetType == Integer.class || targetType == int.class) {
                result = Integer.parseInt(source);
            } else if (targetType == Long.class || targetType == long.class) {
                result = Long.parseLong(source);
            } else if (targetType == Float.class || targetType == float.class) {
                result = Float.valueOf(source);
            } else if (targetType == Double.class || targetType == double.class) {
                result = Double.valueOf(source);
            } else {
                return Optional.empty();
            }
        } catch (NumberFormatException e) {
            return Optional.empty();
        }

        return Optional.of((T) result);
    }
    
    /**
     * Equals to {@code convertTo(source, Byte.class)}. See {@link #convertTo(String, Class)}
     */
    public static byte convertToByte(String source) {
        return convertTo(source, Byte.class);
    }
    
    /**
     * Equals to {@code convertOptionalToByte(source, Byte.class)}. See {@link #convertOptionalTo(String, Class)}
     */
    public static Optional<Byte> convertOptionalToByte(String source) {
        return convertOptionalTo(source, Byte.class);
    }
    
    /**
     * Equals to {@code convertTo(source, Short.class)}. See {@link #convertTo(String, Class)}
     */
    public static short convertToShort(String source) {
        return convertTo(source, Short.class);
    }
    
    /**
     * Equals to {@code convertOptionalToShort(source, Short.class)}. See {@link #convertOptionalTo(String, Class)}
     */
    public static Optional<Short> convertOptionalToShort(String source) {
        return convertOptionalTo(source, Short.class);
    }
    
    /**
     * Equals to {@code convertTo(source, Integer.class)}. See {@link #convertTo(String, Class)}
     */
    public static int convertToInt(String source) {
        return convertTo(source, Integer.class);
    }
    
    /**
     * Equals to {@code convertOptionalToInt(source, Integer.class)}. See {@link #convertOptionalTo(String, Class)}
     */
    public static Optional<Integer> convertOptionalToInt(String source) {
        return convertOptionalTo(source, Integer.class);
    }
    
    /**
     * Equals to {@code convertTo(source, Long.class)}. See {@link #convertTo(String, Class)}
     */
    public static long convertToLong(String source) {
        return convertTo(source, Long.class);
    }
    
    /**
     * Equals to {@code convertOptionalToLong(source, Long.class)}. See {@link #convertOptionalTo(String, Class)}
     */
    public static Optional<Long> convertOptionalToLong(String source) {
        return convertOptionalTo(source, Long.class);
    }
    
    /**
     * Equals to {@code convertTo(source, Float.class)}. See {@link #convertTo(String, Class)}
     */
    public static float convertToFloat(String source) {
        return convertTo(source, Float.class);
    }
    
    /**
     * Equals to {@code convertOptionalToFloat(source, Float.class)}. See {@link #convertOptionalTo(String, Class)}
     */
    public static Optional<Float> convertOptionalToFloat(String source) {
        return convertOptionalTo(source, Float.class);
    }
    
    /**
     * Equals to {@code convertTo(source, Double.class)}. See {@link #convertTo(String, Class)}
     */
    public static double convertToDouble(String source) {
        return convertTo(source, Double.class);
    }
    
    /**
     * Equals to {@code convertOptionalToDouble(source, Double.class)}. See {@link #convertOptionalTo(String, Class)}
     */
    public static Optional<Double> convertOptionalToDouble(String source) {
        return convertOptionalTo(source, Double.class);
    }
    
    /**
     * Equals to {@code convertTo(source, Character.class)}. See {@link #convertTo(String, Class)}
     */
    public static char convertToChar(String source) {
        return convertTo(source, Character.class);
    }
    
    /**
     * Equals to {@code convertOptionalToChar(source, Character.class)}. See {@link #convertOptionalTo(String, Class)}
     */
    public static Optional<Character> convertOptionalToChar(String source) {
        return convertOptionalTo(source, Character.class);
    }
    
    /**
     * Equals to {@code convertTo(source, Boolean.class)}. See {@link #convertTo(String, Class)}
     */
    public static boolean convertToBool(String source) {
        return convertTo(source, Boolean.class);
    }
    
    /**
     * Equals to {@code convertOptionalToBool(source, Boolean.class)}. See {@link #convertOptionalTo(String, Class)}
     */
    public static Optional<Boolean> convertOptionalToBool(String source) {
        return convertOptionalTo(source, Boolean.class);
    }
    
    /**
     * Coerces the given source string to the specified target type using a lenient conversion strategy.
     * <p>
     * For numeric target types, it will parse the string
     * as a number and perform widening or narrowing conversions as needed. For boolean types,
     * only {@code "true"} (case-sensitive) is recognized as {@code true}; only {@code "false"} (case-sensitive)
     * is recognized as {@code false}.
     * </p>
     * Examples:
     * <ul>
     *   <li>{@code coerceTo("123", Integer.class)} → {@code 123}</li>
     *   <li>{@code coerceTo("123", Float.class)} → {@code 123.0f}</li>
     *   <li>{@code coerceTo("true", Boolean.class)} → {@code true}</li>
     *   <li>{@code coerceTo("True", Boolean.class)} → {@code CoerceCastException} (case-sensitive)</li>
     * </ul>
     * Specific cases:
     * <ul>
     *     <li>Empty source {@code ""} will result in coercion failure unless
     *         targetType is {@code String.class} or {@code Object.class}.</li>
     * </ul>
     *
     * @param source     the source string to be coerced; leading and trailing whitespace will
     *                   affect conversion result.
     * @param targetType the target type class to coerce the source into
     * @param <T>        the target type
     * @return the coerced result of type {@code T}
     * @throws CoerceCastException if the coercion fails.
     */
    public static <T> T coerceTo(String source, Class<T> targetType) throws CoerceCastException {
        Optional<T> coerceR = coerceOptionalTo(source, targetType);
        if (coerceR.isPresent()) {
            return coerceR.get();
        }

        throw new CoerceCastException(String.format("Str source '%s' coerceTo target type '%s' failed.", source, targetType.getName()));
    }


    /**
     * Coerces the given source string to the specified target type using a lenient
     * conversion strategy, returning the result inside an {@link Optional}.
     * <p>
     * Unlike the exception‑throwing variant, this method never throws a
     * {@code CoerceCastException}. Instead, it returns {@link Optional#empty()}
     * whenever the conversion cannot be performed or the source is {@code null}.
     * The conversion logic itself remains unchanged:
     * <ul>
     *   <li>For numeric target types, the source is parsed as a number (via
     *       {@link BigDecimal}) and then widened or narrowed as required. Exact
     *       integer conversions (to {@code byte}, {@code short}, {@code int},
     *       {@code long}, or {@link BigInteger}) will result in an empty
     *       {@code Optional} if the value has a fractional part or overflows.</li>
     *   <li>For {@code boolean} / {@code Boolean}, only the exact literals {@code "true"} and {@code "false"}
     *     (case‑sensitive) are accepted for booleans; any other string is considered
     *      invalid. </li>
     *   <li>If the target type is {@code String} or {@code Object}, the source is returned as‑is.</li>
     *   <li>Empty source {@code ""} will result in an empty {@code Optional} unless
     *       targetType is {@code String.class} or {@code Object.class}.</li>
     * </ul>
     *
     * <p><b>Examples:</b>
     * <pre>{@code
     * coerceOptionalTo("123", Integer.class)   => Optional[123]
     * coerceOptionalTo("123", Float.class)     => Optional[123.0f]
     * coerceOptionalTo("true", Boolean.class)  => Optional[true]
     * coerceOptionalTo("True", Boolean.class)  => Optional.empty   // case‑sensitive
     * coerceOptionalTo(null, Integer.class)    => NPE
     * coerceOptionalTo("abc", Integer.class)   => Optional.empty
     * }</pre>
     *
     * @param source     the string to coerce; may be {@code null}
     * @param targetType the target type class; must not be {@code null}
     * @param <T>        the target type
     * @throws NullPointerException if source or targetType is null
     * @return an {@code Optional<T>} containing the coerced value, or
     *         {@link Optional#empty()} if coercion is not possible
     */
    public static <T> Optional<T> coerceOptionalTo(String source, Class<T> targetType) {
        if (source == null) {
            throw new NullPointerException("source cannot be null!");
        }

        if (targetType == null) {
            throw new NullPointerException("targetType cannot be null!");
        }

        if (targetType == String.class || targetType == Object.class) {
            return Optional.of((T) source);
        }

        if (source.isEmpty()) {
            return Optional.empty();
        }

        if (targetType == Boolean.class || targetType == boolean.class) {
            if ("true".equals(source)) {
                return (Optional<T>) Optional.of(true);
            } else if ("false".equals(source)) {
                return (Optional<T>) Optional.of(false);
            } else {
                return Optional.empty();
            }
        }

        if (targetType == Character.class || targetType == char.class) {
            return Optional.of((T) Character.valueOf(source.charAt(0)));
        }

        try {
            BigDecimal decimal = new BigDecimal(source);

            if (targetType == Byte.class || targetType == byte.class) {
                return (Optional<T>) Optional.of(decimal.byteValueExact());
            }
            if (targetType == Short.class || targetType == short.class) {
                return (Optional<T>) Optional.of(decimal.shortValueExact());
            }
            if (targetType == Integer.class || targetType == int.class) {
                return (Optional<T>) Optional.of(decimal.intValueExact());
            }
            if (targetType == Long.class || targetType == long.class) {
                return (Optional<T>) Optional.of(decimal.longValueExact());
            }
            if (targetType == Float.class || targetType == float.class) {
                return (Optional<T>) Optional.of(decimal.floatValue());
            }
            if (targetType == Double.class || targetType == double.class) {
                return (Optional<T>) Optional.of(decimal.doubleValue());
            }
            if (targetType == BigInteger.class) {
                return Optional.of(targetType.cast(decimal.toBigIntegerExact()));
            }
            if (targetType == BigDecimal.class) {
                return Optional.of(targetType.cast(decimal));
            }
        } catch (NumberFormatException | ArithmeticException ex) {
            return Optional.empty();
        }

        // not support type
        return Optional.empty();
    }

    /**
     * Equals to {@code coerceTo(source, Byte.class)}. See {@link #coerceTo(String, Class)}
     */
    public static byte coerceToByte(String source) {
        return coerceTo(source, Byte.class);
    }

    /**
     * Equals to {@code coerceOptionalToByte(source, Byte.class)}. See {@link #coerceOptionalTo(String, Class)}
     */
    public static Optional<Byte> coerceOptionalToByte(String source) {
        return coerceOptionalTo(source, Byte.class);
    }

    /**
     * Equals to {@code coerceTo(source, Short.class)}. See {@link #coerceTo(String, Class)}
     */
    public static short coerceToShort(String source) {
        return coerceTo(source, Short.class);
    }

    /**
     * Equals to {@code coerceOptionalToShort(source, Short.class)}. See {@link #coerceOptionalTo(String, Class)}
     */
    public static Optional<Short> coerceOptionalToShort(String source) {
        return coerceOptionalTo(source, Short.class);
    }

    /**
     * Equals to {@code coerceTo(source, Integer.class)}. See {@link #coerceTo(String, Class)}
     */
    public static int coerceToInt(String source) {
        return coerceTo(source, Integer.class);
    }

    /**
     * Equals to {@code coerceOptionalToInt(source, Integer.class)}. See {@link #coerceOptionalTo(String, Class)}
     */
    public static Optional<Integer> coerceOptionalToInt(String source) {
        return coerceOptionalTo(source, Integer.class);
    }

    /**
     * Equals to {@code coerceTo(source, Long.class)}. See {@link #coerceTo(String, Class)}
     */
    public static long coerceToLong(String source) {
        return coerceTo(source, Long.class);
    }

    /**
     * Equals to {@code coerceOptionalToLong(source, Long.class)}. See {@link #coerceOptionalTo(String, Class)}
     */
    public static Optional<Long> coerceOptionalToLong(String source) {
        return coerceOptionalTo(source, Long.class);
    }

    /**
     * Equals to {@code coerceTo(source, Float.class)}. See {@link #coerceTo(String, Class)}
     */
    public static float coerceToFloat(String source) {
        return coerceTo(source, Float.class);
    }

    /**
     * Equals to {@code coerceOptionalToFloat(source, Float.class)}. See {@link #coerceOptionalTo(String, Class)}
     */
    public static Optional<Float> coerceOptionalToFloat(String source) {
        return coerceOptionalTo(source, Float.class);
    }

    /**
     * Equals to {@code coerceTo(source, Double.class)}. See {@link #coerceTo(String, Class)}
     */
    public static double coerceToDouble(String source) {
        return coerceTo(source, Double.class);
    }

    /**
     * Equals to {@code coerceOptionalToDouble(source, Double.class)}. See {@link #coerceOptionalTo(String, Class)}
     */
    public static Optional<Double> coerceOptionalToDouble(String source) {
        return coerceOptionalTo(source, Double.class);
    }

    /**
     * Equals to {@code coerceTo(source, Character.class)}. See {@link #coerceTo(String, Class)}
     */
    public static char coerceToChar(String source) {
        return coerceTo(source, Character.class);
    }

    /**
     * Equals to {@code coerceOptionalToChar(source, Character.class)}. See {@link #coerceOptionalTo(String, Class)}
     */
    public static Optional<Character> coerceOptionalToChar(String source) {
        return coerceOptionalTo(source, Character.class);
    }

    /**
     * Equals to {@code coerceTo(source, Boolean.class)}. See {@link #coerceTo(String, Class)}
     */
    public static boolean coerceToBool(String source) {
        return coerceTo(source, Boolean.class);
    }

    /**
     * Equals to {@code coerceOptionalToBool(source, Boolean.class)}. See {@link #coerceOptionalTo(String, Class)}
     */
    public static Optional<Boolean> coerceOptionalToBool(String source) {
        return coerceOptionalTo(source, Boolean.class);
    }


    /**
     * Interprets the given string as the specified target type and returns the
     * resulting value directly. This is a convenience wrapper around
     * {@link #interpretOptionalTo(String, Class)} that unwraps the
     * {@link Optional} and throws an {@link InterpretCastException} when the
     * interpretation fails.
     * <p>
     * The interpretation rules are identical to those of
     * {@link #interpretOptionalTo(String, Class)} and
     * {@link ConvertChecker#isInterpretable(String, Class)}. In summary:
     * <ul>
     *   <li>Leading and trailing whitespace in {@code source} is removed before
     *       processing unless the targetType is {@code String.class} or {@code Object.class}.</li>
     *   <li>For numeric target types ({@code Integer}, {@code Long}, {@code Short},
     *       {@code Byte}, {@code Float}, {@code Double} and their primitive
     *       counterparts), the string is parsed into the corresponding numeric value.
     *       If the value cannot be represented exactly in the target type (for example,
     *       truncation for {@code Float}), the interpretation fails and an exception
     *       is thrown.</li>
     *   <li>For {@code Boolean} and {@code boolean} targets, lenient parsing rules
     *       apply:
     *       <ul>
     *         <li>Single-character strings: all strings contained in
     *         {@link ConvertChecker#getTrueInterpretableStrs()} are interpreted as
     *         {@code true} (defaults include {@code 'T'}, {@code 't'}, {@code 'Y'},
     *         {@code 'y'}, and {@code '1'}); all strings contained in
     *         {@link ConvertChecker#getFalseInterpretableStrs()} are interpreted as
     *         {@code false} (defaults include {@code 'F'}, {@code 'f'}, {@code 'N'},
     *         {@code 'n'}, and {@code '0'}).</li>
     *         <li>Multi-character strings: case-insensitive comparison with
     *         {@code "true"} and {@code "false"}. Any other string is not
     *         interpretable.</li>
     *       </ul>
     *   </li>
     *   <li>For enum target types, the source string is matched case-insensitively
     *       against the names of the enum constants. Only exact matches (ignoring
     *       case) succeed. Specifying {@code Enum.class} itself always results in an
     *       exception.</li>
     *   <li>All other target types are not supported and will result in an exception.</li>
     * </ul>
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code interpretTo("123", Integer.class)} returns {@code 123}.</li>
     *   <li>{@code interpretOptionalTo("123", Float.class)} returns
     *       {@code Optional.of(123.0f)}.</li>
     *   <li>{@code interpretTo("123.12", Float.class)} returns {@code 123.12f}.</li>
     *   <li>{@code interpretTo("123.13324234234", Double.class)} returns
     *       {@code 123.13324234234}.</li>
     *   <li>{@code interpretTo("123.13324234234", Float.class)} throws
     *       {@link InterpretCastException} (truncation would occur).</li>
     *   <li>{@code interpretTo("true", Boolean.class)} returns {@code true}.</li>
     *   <li>{@code interpretTo("True", Boolean.class)} returns {@code true}.</li>
     *   <li>{@code interpretTo("T", Boolean.class)} and
     *       {@code interpretTo("y", Boolean.class)} both return {@code true}.</li>
     *   <li>{@code interpretTo("false", Boolean.class)} returns {@code false}.</li>
     *   <li>{@code interpretTo("no", Boolean.class)} throws
     *       {@link InterpretCastException}.</li>
     *   <li>Given an enum {@code TestEnum} with constant {@code Enum1}:
     *       {@code interpretTo("Enum1", TestEnum.class)} returns
     *       {@code TestEnum.Enum1};
     *       {@code interpretTo("ENUM1", TestEnum.class)} also returns
     *       {@code TestEnum.Enum1}.</li>
     * </ul>
     *
     * @param <T>        the target type
     * @param source     the string to interpret; leading and trailing whitespace is trimmed
     *                   unless the target type is {@code String} or {@code Object},
     *                   in which case the original string (without trimming) is returned.
     * @param targetType the class of the target type (accepts both wrapper classes and
     *                   their primitive counterparts, e.g., {@code Boolean.class} and
     *                   {@code boolean.class})
     * @return the interpreted value of type {@code T}
     * @throws NullPointerException if {@code source} or {@code targetType} is {@code null}
     * @throws InterpretCastException if the source string cannot be successfully
     *         interpreted as the target type, with a message describing the failure
     * @see #interpretOptionalTo(String, Class)
     * @see ConvertChecker#isInterpretable(String, Class)
     * @see ConvertChecker#getTrueInterpretableStrs()
     * @see ConvertChecker#getFalseInterpretableStrs()
     */
    public static <T> T interpretTo(String source, Class<T> targetType) throws InterpretCastException {
        Optional<T> interpretR = interpretOptionalTo(source, targetType);
        if (interpretR.isPresent()) {
            return interpretR.get();
        }

        throw new InterpretCastException(String.format("Str source '%s' interpretTo target type '%s' failed.", source, targetType.getName()));
    }

    /**
     * Attempts to interpret the given string as the specified target type, wrapping the
     * resulting value in an {@link Optional}. If the interpretation succeeds, an
     * {@code Optional} containing the converted value is returned; otherwise, an
     * empty {@code Optional} is returned.
     * <p>
     * This method applies the same interpretation rules as
     * {@link ConvertChecker#isInterpretable(String, Class)}. In summary:
     * <ul>
     *   <li>Leading and trailing whitespace in {@code source} is removed before
     *       processing unless the targetType is {@code String.class} or {@code Object.class},
     *       in which case the original string is returned.</li>
     *   <li>For numeric target types (e.g., {@code Integer}, {@code Long},
     *       {@code Short}, {@code Byte}, {@code Float}, {@code Double} and their
     *       primitive counterparts), the string is parsed into the corresponding
     *       numeric value. If the value in decimal cannot be represented exactly in the target
     *       type (for example, truncation for {@code Float}), the interpretation
     *       fails and an empty {@code Optional} is returned.(some big integer are passed away)</li>
     *   <li>For {@code Boolean} and {@code boolean} targets, the following lenient
     *       rules apply:
     *       <ul>
     *         <li>Single-character strings: All strings contained in {@link ConvertChecker#getTrueInterpretableStrs()}
     *         are interpreted as {@code true}, which contains {@code 'T'}, {@code 't'}, {@code 'Y'},
     *         {@code 'y'} and {@code '1'} in default;<br/>
     *         All strings contained in {@link ConvertChecker#getFalseInterpretableStrs()} are interpreted as {@code false},
     *         which contains {@code 'F'}, {@code 'f'}, {@code 'N'}, {@code 'n'}, and
     *             {@code '0'} in default.</li>
     *         <li>Multi-character strings: case-insensitive comparison with
     *             {@code "true"} and {@code "false"}. Any other string is not
     *             interpretable.</li>
     *       </ul>
     *   </li>
     *   <li>For {@code Enum} target types, the source string is matched
     *       case-insensitively against the names of the enum constants. Only exact
     *       matches (ignoring case) succeed. Specifying {@code Enum.class} itself
     *       always results in an empty {@code Optional}.</li>
     *   <li>Empty source {@code ""} will result in an empty {@code Optional} unless
     *       the targetType is {@code String.class} or {@code Object.class}.</li>
     *   <li>For all other target types, an empty {@code Optional} is returned.</li>
     * </ul>
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code interpretOptionalTo("123", Integer.class)} returns
     *       {@code Optional.of(123)}.</li>
     *   <li>{@code interpretOptionalTo("123", Float.class)} returns
     *       {@code Optional.of(123.0f)}.</li>
     *   <li>{@code interpretOptionalTo("123.12", Float.class)} returns
     *       {@code Optional.of(123.12f)}.</li>
     *   <li>{@code interpretOptionalTo("123.13324234234", Double.class)} returns
     *       {@code Optional.of(123.13324234234)}.</li>
     *   <li>{@code interpretOptionalTo("123.13324234234", Float.class)} returns
     *       {@code Optional.empty()} (truncation would occur).</li>
     *   <li>{@code interpretOptionalTo("true", Boolean.class)} returns
     *       {@code Optional.of(true)}.</li>
     *   <li>{@code interpretOptionalTo("True", Boolean.class)} returns
     *       {@code Optional.of(true)}.</li>
     *   <li>{@code interpretOptionalTo("T", Boolean.class)} and
     *       {@code interpretOptionalTo("y", Boolean.class)} both return
     *       {@code Optional.of(true)}.</li>
     *   <li>{@code interpretOptionalTo("false", Boolean.class)} returns
     *       {@code Optional.of(false)}.</li>
     *   <li>{@code interpretOptionalTo("no", Boolean.class)} returns
     *       {@code Optional.empty()}.</li>
     *   <li>Given an enum {@code TestEnum} with constant {@code Enum1}:
     *       {@code interpretOptionalTo("Enum1", TestEnum.class)} returns
     *       {@code Optional.of(TestEnum.Enum1)};
     *       {@code interpretOptionalTo("ENUM1", TestEnum.class)} also returns
     *       {@code Optional.of(TestEnum.Enum1)}.</li>
     * </ul>
     *
     * @param <T>        the target type
     * @param source     the string to interpret; leading and trailing whitespace is trimmed
     *                   unless the target type is {@code String} or {@code Object},
     *                   in which case the original string (without trimming) is returned.
     * @param targetType the class of the target type (accepts both wrapper classes and
     *                   their primitive counterparts, e.g., {@code Boolean.class} and
     *                   {@code boolean.class})
     * @return an {@code Optional} containing the interpreted value if the source can be
     *         successfully interpreted as the target type; otherwise {@code Optional.empty()}
     * @throws NullPointerException if {@code source} or {@code targetType} is {@code null}
     * @see ConvertChecker#isInterpretable(String, Class)
     */
    public static <T> Optional<T> interpretOptionalTo(String source, Class<T> targetType) {
        if (source == null) {
            throw new NullPointerException("null source");
        }
        if (targetType == null) {
            throw new NullPointerException("null targetType");
        }

        if (targetType == String.class || targetType == Object.class) {
            return Optional.of((T) source);
        }

        if (source.isEmpty()) {
            return Optional.empty();
        }

        String trimmed = source.trim();
        if (trimmed.isEmpty()) {
            return Optional.empty();
        }

        // Boolean handling
        if (targetType == Boolean.class) {
            if (ConvertChecker.getTrueInterpretableStrs().contains(trimmed)
                || "true".equalsIgnoreCase(trimmed)) {
                return Optional.of(targetType.cast(true));
            }
            if (ConvertChecker.getFalseInterpretableStrs().contains(trimmed)
                || "false".equalsIgnoreCase(trimmed)) {
                return Optional.of(targetType.cast(false));
            }

            return Optional.empty();
        }
        if (targetType == boolean.class) {
            if (ConvertChecker.getTrueInterpretableStrs().contains(trimmed)
                    || "true".equalsIgnoreCase(trimmed)) {
                return Optional.of((T) Boolean.TRUE);
            }
            if (ConvertChecker.getFalseInterpretableStrs().contains(trimmed)
                    || "false".equalsIgnoreCase(trimmed)) {
                return Optional.of((T) Boolean.FALSE);
            }

            return Optional.empty();
        }

        if (targetType == Character.class || targetType == char.class) {
            return Optional.of((T) Character.valueOf(trimmed.charAt(0)));
        }

        // Integer types
        if (targetType == Integer.class || targetType == int.class) {
            try {
                return (Optional<T>) Optional.of(Integer.parseInt(trimmed));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
        if (targetType == Long.class || targetType == long.class) {
            try {
                return (Optional<T>) Optional.of(Long.parseLong(trimmed));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
        if (targetType == Short.class || targetType == short.class) {
            try {
                return (Optional<T>) Optional.of(Short.parseShort(trimmed));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
        if (targetType == Byte.class || targetType == byte.class) {
            try {
                return (Optional<T>) Optional.of(Byte.parseByte(trimmed));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }

        // Float with truncation check
        if (targetType == Float.class || targetType == float.class) {
            //if it can be converted into integer, float is ok.
            if (ConvertChecker.isInterpretableToInt(trimmed)) {
                return (Optional<T>) Optional.of(Float.parseFloat(trimmed));
            }

            try {
                float f = Float.parseFloat(trimmed);
                // Reject if the conversion caused truncation
                if (Float.toString(f).equals(trimmed)) {
                    return (Optional<T>) Optional.of(f);
                }
                return Optional.empty();
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }

        // Double
        if (targetType == Double.class || targetType == double.class) {
            try {
                return (Optional<T>) Optional.of(Double.parseDouble(trimmed));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }

        // Enum types
        if (targetType.isEnum()) {
            if (targetType == Enum.class) {
                return Optional.empty();
            }
            for (T constant : targetType.getEnumConstants()) {
                if (((Enum<?>) constant).name().equalsIgnoreCase(trimmed)) {
                    return Optional.of(constant);
                }
            }
            return Optional.empty();
        }

        // All other types
        return Optional.empty();
    }

    /**
     * Equals to {@code interpretTo(source, Byte.class)}. See {@link #interpretTo(String, Class)}
     */
    public static byte interpretToByte(String source) {
        return interpretTo(source, Byte.class);
    }

    /**
     * Equals to {@code interpretOptionalToByte(source, Byte.class)}. See {@link #interpretOptionalTo(String, Class)}
     */
    public static Optional<Byte> interpretOptionalToByte(String source) {
        return interpretOptionalTo(source, Byte.class);
    }

    /**
     * Equals to {@code interpretTo(source, Short.class)}. See {@link #interpretTo(String, Class)}
     */
    public static short interpretToShort(String source) {
        return interpretTo(source, Short.class);
    }

    /**
     * Equals to {@code interpretOptionalToShort(source, Short.class)}. See {@link #interpretOptionalTo(String, Class)}
     */
    public static Optional<Short> interpretOptionalToShort(String source) {
        return interpretOptionalTo(source, Short.class);
    }

    /**
     * Equals to {@code interpretTo(source, Integer.class)}. See {@link #interpretTo(String, Class)}
     */
    public static int interpretToInt(String source) {
        return interpretTo(source, Integer.class);
    }

    /**
     * Equals to {@code interpretOptionalToInt(source, Integer.class)}. See {@link #interpretOptionalTo(String, Class)}
     */
    public static Optional<Integer> interpretOptionalToInt(String source) {
        return interpretOptionalTo(source, Integer.class);
    }

    /**
     * Equals to {@code interpretTo(source, Long.class)}. See {@link #interpretTo(String, Class)}
     */
    public static long interpretToLong(String source) {
        return interpretTo(source, Long.class);
    }

    /**
     * Equals to {@code interpretOptionalToLong(source, Long.class)}. See {@link #interpretOptionalTo(String, Class)}
     */
    public static Optional<Long> interpretOptionalToLong(String source) {
        return interpretOptionalTo(source, Long.class);
    }

    /**
     * Equals to {@code interpretTo(source, Float.class)}. See {@link #interpretTo(String, Class)}
     */
    public static float interpretToFloat(String source) {
        return interpretTo(source, Float.class);
    }

    /**
     * Equals to {@code interpretOptionalToFloat(source, Float.class)}. See {@link #interpretOptionalTo(String, Class)}
     */
    public static Optional<Float> interpretOptionalToFloat(String source) {
        return interpretOptionalTo(source, Float.class);
    }

    /**
     * Equals to {@code interpretTo(source, Double.class)}. See {@link #interpretTo(String, Class)}
     */
    public static double interpretToDouble(String source) {
        return interpretTo(source, Double.class);
    }

    /**
     * Equals to {@code interpretOptionalToDouble(source, Double.class)}. See {@link #interpretOptionalTo(String, Class)}
     */
    public static Optional<Double> interpretOptionalToDouble(String source) {
        return interpretOptionalTo(source, Double.class);
    }

    /**
     * Equals to {@code interpretTo(source, Character.class)}. See {@link #interpretTo(String, Class)}
     */
    public static char interpretToChar(String source) {
        return interpretTo(source, Character.class);
    }

    /**
     * Equals to {@code interpretOptionalToChar(source, Character.class)}. See {@link #interpretOptionalTo(String, Class)}
     */
    public static Optional<Character> interpretOptionalToChar(String source) {
        return interpretOptionalTo(source, Character.class);
    }

    /**
     * Equals to {@code interpretTo(source, Boolean.class)}. See {@link #interpretTo(String, Class)}
     */
    public static boolean interpretToBool(String source) {
        return interpretTo(source, Boolean.class);
    }

    /**
     * Equals to {@code interpretOptionalToBool(source, Boolean.class)}. See {@link #interpretOptionalTo(String, Class)}
     */
    public static Optional<Boolean> interpretOptionalToBool(String source) {
        return interpretOptionalTo(source, Boolean.class);
    }

    /**
     * Coerces or interprets the given string as the specified target type and returns
     * the resulting value directly. This is a convenience wrapper around
     * {@link #coerceOrInterpretOptionalTo(String, Class)} that unwraps the
     * {@link Optional} and throws an {@link InterpretCastException} when the
     * conversion fails.
     * <p>
     * The conversion rules are identical to those of
     * {@link #coerceOrInterpretOptionalTo(String, Class)}. In summary, the source
     * string is first trimmed, then attempted to be interpreted precisely (without
     * loss of precision) and, if that fails, coerced leniently (which may truncate
     * values, e.g., for {@code Float}). The following types are supported:
     * <ul>
     *   <li>{@code Boolean / boolean} (lenient single-char and case-insensitive matching)</li>
     *   <li>{@code Integer / int}, {@code Long / long}, {@code Short / short}, {@code Byte / byte}</li>
     *   <li>{@code Float / float} (interpretation rejects truncation; coercion accepts it)</li>
     *   <li>{@code Double / double}</li>
     *   <li>Enum types (case-insensitive constant name matching; {@code Enum.class} itself is unsupported)</li>
     * </ul>
     * Other target types are not supported and will result in an exception.
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code coerceOrInterpretTo("123.13324234234", Float.class)} returns
     *       {@code 123.13324f} (coerced, precision lost).</li>
     *   <li>{@code coerceOrInterpretTo("123", Integer.class)} returns
     *       {@code 123}.</li>
     *   <li>{@code coerceOrInterpretTo("True", Boolean.class)} returns
     *       {@code true}.</li>
     *   <li>{@code coerceOrInterpretTo("y", boolean.class)} returns
     *       {@code true}.</li>
     *   <li>{@code coerceOrInterpretTo("not_a_number", Double.class)} throws
     *       {@link InterpretCastException}.</li>
     *   <li>Given enum {@code MyEnum} with constant {@code VALUE}:
     *       {@code coerceOrInterpretTo("value", MyEnum.class)} returns
     *       {@code MyEnum.VALUE}.</li>
     * </ul>
     *
     * @param <T>        the target type
     * @param source     the string to convert; leading and trailing whitespace is trimmed
     *                   unless the target type is {@code String} or {@code Object},
     *                   in which case the original string (without trimming) is returned.
     * @param targetType the class of the target type (accepts wrapper classes and primitive types,
     *                   e.g., {@code Boolean.class}, {@code boolean.class}, {@code Float.class})
     * @return the converted value of type {@code T}
     * @throws NullPointerException if {@code source} or {@code targetType} is {@code null}
     * @throws InterpretCastException if the source string cannot be coerced or interpreted
     *         as the target type, with a message describing the failure.
     * @see #coerceOrInterpretOptionalTo(String, Class)
     * @see ConvertChecker#isCoercibleWithInterpretable(String, Class)
     */
    public static <T> T coerceOrInterpretTo(String source, Class<T> targetType) throws InterpretCastException {
        Optional<T> result = coerceOrInterpretOptionalTo(source, targetType);
        if (result.isPresent()) {
            return result.get();
        }

        throw new InterpretCastException(String.format("Str source '%s' coerceOrInterpretTo target type '%s' failed.", source, targetType.getName()));
    }

    /**
     * Attempts to coerce or interpret the given string as the specified target type,
     * wrapping the resulting value in an {@link Optional}. If the conversion succeeds
     * (via either precise interpretation or lenient coercion), an {@code Optional}
     * containing the converted value is returned; otherwise, an empty {@code Optional}
     * is returned.
     * <p>
     * This method applies the same combined rules as
     * {@link ConvertChecker#isCoercibleWithInterpretable(String, Class)}:
     * <ul>
     *   <li><b>Interpretation</b> (exact, no loss of precision) is attempted first,
     *       following the rules of {@link ConvertChecker#isInterpretable(String, Class)}.
     *       For floating-point types, this means the string must be representable
     *       without truncation.</li>
     *   <li><b>Coercion</b> (lenient, may lose precision) is used as a fallback when
     *       precise interpretation fails. For example, a double-valued string with many
     *       decimals can be coerced to {@code Float} even if truncation occurs.</li>
     *   <li>The overall conversion is considered successful if either strategy succeeds.</li>
     * </ul>
     *
     * <p>Conversion details for supported target types:
     * <ul>
     *   <li>Leading and trailing whitespace in {@code source} is removed before processing
     *       unless the targetType is {@code String.class} or {@code Object.class},
     *       in which case the original string is returned.</li>
     *   <li>For {@code Boolean} and {@code boolean}: follows lenient parsing:
     *       <ul>
     *         <li>Single-character strings: {@code "T"}, {@code "t"}, {@code "Y"},
     *             {@code "y"}, and {@code "1"} → {@code true};
     *             {@code "F"}, {@code "f"}, {@code "N"}, {@code "n"}, and {@code "0"} → {@code false}.</li>
     *         <li>Multi-character strings: case-insensitive comparison with {@code "true"}
     *             and {@code "false"}.</li>
     *       </ul>
     *   </li>
     *   <li>For integer types ({@code Integer}, {@code Long}, {@code Short}, {@code Byte}
     *       and primitives): parsed via corresponding {@code parseXXX} methods; both
     *       strategies are equivalent.</li>
     *   <li>For {@code Float} and {@code float}: precise interpretation rejects strings
     *       that cause truncation; coercion accepts them and performs the truncating
     *       conversion.</li>
     *   <li>For {@code Double} and {@code double}: both strategies parse successfully
     *       if the string represents a valid double.</li>
     *   <li>For enum types: matched case-insensitively against enum constant names.
     *       Specifying {@code Enum.class} itself always fails.</li>
     *   <li>Other target types are not supported and always result in an empty
     *       {@code Optional}.</li>
     * </ul>
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code coerceOrInterpretOptionalTo("123.13324234234", Float.class)}
     *       returns {@code Optional.of(123.13324f)} (or the closest representable
     *       float), even though precision is lost.</li>
     *   <li>{@code coerceOrInterpretOptionalTo("123", Integer.class)} returns
     *       {@code Optional.of(123)}.</li>
     *   <li>{@code coerceOrInterpretOptionalTo("True", Boolean.class)} returns
     *       {@code Optional.of(true)}.</li>
     *   <li>{@code coerceOrInterpretOptionalTo("y", boolean.class)} returns
     *       {@code Optional.of(true)}.</li>
     *   <li>{@code coerceOrInterpretOptionalTo("not_a_number", Double.class)}
     *       returns {@code Optional.empty()}.</li>
     *   <li>Given enum {@code MyEnum} with constant {@code VALUE}:
     *       {@code coerceOrInterpretOptionalTo("value", MyEnum.class)} returns
     *       {@code Optional.of(MyEnum.VALUE)}.</li>
     * </ul>
     *
     * @param <T>        the target type
     * @param source     the string to convert; leading and trailing whitespace is trimmed
     *                   unless the target type is {@code String} or {@code Object},
     *                   in which case the original string (without trimming) is returned.
     * @param targetType the class of the target type (accepts wrapper classes and primitive types,
     *                   e.g., {@code Boolean.class}, {@code boolean.class}, {@code Float.class})
     * @return an {@code Optional} containing the converted value if the source can be coerced or
     *         interpreted as the target type; otherwise {@code Optional.empty()}
     * @throws NullPointerException if {@code source} or {@code targetType} is {@code null}
     * @see ConvertChecker#isCoercibleWithInterpretable(String, Class)
     * @see ConvertChecker#isInterpretable(String, Class)
     */
    public static <T> Optional<T> coerceOrInterpretOptionalTo(String source, Class<T> targetType) {
        Optional<T> interpretR = interpretOptionalTo(source, targetType);
        if (interpretR.isPresent()) {
            return interpretR;
        }

        return coerceOptionalTo(source, targetType);
    }

    /**
     * Equals to {@code coerceOrInterpretTo(source, Byte.class)}. See {@link #coerceOrInterpretTo(String, Class)}
     */
    public static byte coerceOrInterpretToByte(String source) {
        return coerceOrInterpretTo(source, Byte.class);
    }

    /**
     * Equals to {@code coerceOrInterpretOptionalToByte(source, Byte.class)}. See {@link #coerceOrInterpretOptionalTo(String, Class)}
     */
    public static Optional<Byte> coerceOrInterpretOptionalToByte(String source) {
        return coerceOrInterpretOptionalTo(source, Byte.class);
    }

    /**
     * Equals to {@code coerceOrInterpretTo(source, Short.class)}. See {@link #coerceOrInterpretTo(String, Class)}
     */
    public static short coerceOrInterpretToShort(String source) {
        return coerceOrInterpretTo(source, Short.class);
    }

    /**
     * Equals to {@code coerceOrInterpretOptionalToShort(source, Short.class)}. See {@link #coerceOrInterpretOptionalTo(String, Class)}
     */
    public static Optional<Short> coerceOrInterpretOptionalToShort(String source) {
        return coerceOrInterpretOptionalTo(source, Short.class);
    }

    /**
     * Equals to {@code coerceOrInterpretTo(source, Integer.class)}. See {@link #coerceOrInterpretTo(String, Class)}
     */
    public static int coerceOrInterpretToInt(String source) {
        return coerceOrInterpretTo(source, Integer.class);
    }

    /**
     * Equals to {@code coerceOrInterpretOptionalToInt(source, Integer.class)}. See {@link #coerceOrInterpretOptionalTo(String, Class)}
     */
    public static Optional<Integer> coerceOrInterpretOptionalToInt(String source) {
        return coerceOrInterpretOptionalTo(source, Integer.class);
    }

    /**
     * Equals to {@code coerceOrInterpretTo(source, Long.class)}. See {@link #coerceOrInterpretTo(String, Class)}
     */
    public static long coerceOrInterpretToLong(String source) {
        return coerceOrInterpretTo(source, Long.class);
    }

    /**
     * Equals to {@code coerceOrInterpretOptionalToLong(source, Long.class)}. See {@link #coerceOrInterpretOptionalTo(String, Class)}
     */
    public static Optional<Long> coerceOrInterpretOptionalToLong(String source) {
        return coerceOrInterpretOptionalTo(source, Long.class);
    }

    /**
     * Equals to {@code coerceOrInterpretTo(source, Float.class)}. See {@link #coerceOrInterpretTo(String, Class)}
     */
    public static float coerceOrInterpretToFloat(String source) {
        return coerceOrInterpretTo(source, Float.class);
    }

    /**
     * Equals to {@code coerceOrInterpretOptionalToFloat(source, Float.class)}. See {@link #coerceOrInterpretOptionalTo(String, Class)}
     */
    public static Optional<Float> coerceOrInterpretOptionalToFloat(String source) {
        return coerceOrInterpretOptionalTo(source, Float.class);
    }

    /**
     * Equals to {@code coerceOrInterpretTo(source, Double.class)}. See {@link #coerceOrInterpretTo(String, Class)}
     */
    public static double coerceOrInterpretToDouble(String source) {
        return coerceOrInterpretTo(source, Double.class);
    }

    /**
     * Equals to {@code coerceOrInterpretOptionalToDouble(source, Double.class)}. See {@link #coerceOrInterpretOptionalTo(String, Class)}
     */
    public static Optional<Double> coerceOrInterpretOptionalToDouble(String source) {
        return coerceOrInterpretOptionalTo(source, Double.class);
    }

    /**
     * Equals to {@code coerceOrInterpretTo(source, Character.class)}. See {@link #coerceOrInterpretTo(String, Class)}
     */
    public static char coerceOrInterpretToChar(String source) {
        return coerceOrInterpretTo(source, Character.class);
    }

    /**
     * Equals to {@code coerceOrInterpretOptionalToChar(source, Character.class)}. See {@link #coerceOrInterpretOptionalTo(String, Class)}
     */
    public static Optional<Character> coerceOrInterpretOptionalToChar(String source) {
        return coerceOrInterpretOptionalTo(source, Character.class);
    }

    /**
     * Equals to {@code coerceOrInterpretTo(source, Boolean.class)}. See {@link #coerceOrInterpretTo(String, Class)}
     */
    public static boolean coerceOrInterpretToBool(String source) {
        return coerceOrInterpretTo(source, Boolean.class);
    }

    /**
     * Equals to {@code coerceOrInterpretOptionalToBool(source, Boolean.class)}. See {@link #coerceOrInterpretOptionalTo(String, Class)}
     */
    public static Optional<Boolean> coerceOrInterpretOptionalToBool(String source) {
        return coerceOrInterpretOptionalTo(source, Boolean.class);
    }
}
