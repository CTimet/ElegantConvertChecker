package io.github.ctimetbukii.elegantconvertchecker;

import java.util.Optional;

import static io.github.ctimetbukii.elegantconvertchecker.ConvertChecker.isConvertible;

public class Converter {
    /**
     * <p>Convert strictly the source str to the target type. For example: </p>
     * <code>convertTo("123", Integer.class)</code> returns 123. <br/>
     * <code>convertTo("123", Float.class)</code> throws ConvertCastException because 123 is not a float type.<br/>
     * <code>convertTo("true", Boolean.class)</code> returns true.<br/>
     * <code>convertTo("True", Boolean.class)</code> returns false.
     *
     * @param source source str
     * @param targetType target convert type class
     * @return converted result. If conversion fails, it will throw ConvertCastException
     * @param <T> target type
     * @throws ConvertCastException when conversion fails.
     */
    public static <T> T convertTo(String source, Class<T> targetType) throws ConvertCastException {
        Optional<T> convertR = convertToOptional(source, targetType);
        if (convertR.isPresent()) {
            return convertR.get();
        }

        throw new ConvertCastException(String.format("Str source '%s' convertTo target type '%s' failed.", source, targetType.getName()));
    }

    public static <T> Optional<T> convertToOptional(String source, Class<T> targetType) {
        if (source == null || targetType == null) {
            throw new IllegalArgumentException("source and targetType must not be null");
        }

        if (!isConvertible(source, targetType)) {
            return Optional.empty();
        }

        Object result;
        if (targetType == String.class || targetType == Object.class) {
            result = source;
        } else if (targetType.isEnum()) {
            for (Object constant : targetType.getEnumConstants()) {
                if (((Enum<?>) constant).name().equals(source)) {
                    result = constant;
                    break;
                }
            }

            throw new ConvertCastException("Enum constant not found: " + source);
        } else if (targetType == Boolean.class || targetType == boolean.class) {
            result = Boolean.parseBoolean(source);   // parseBoolean 只认 "true"（小写），其他均为 false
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

        return Optional.of((T) result);
    }

    /**
     * <p>Coerce the source str to the target type. For example: </p>
     * <code>coerceTo("123", Integer.class)</code> returns 123.<br/>
     * <code>coerceTo("123", Float.class)</code> returns 123.00.<br/>
     * <code>coerceTo("true", Boolean.class)</code> returns true.<br/>
     * <code>coerceTo("True", Boolean.class)</code> returns false.
     *
     * @param source source str
     * @param targetType target coerce type class
     * @return coerced result. If conversion fails, it will return null.
     * @param <T> target type
     */
    public static <T> T coerceTo(String source, Class<T> targetType) throws CoerceCastException {
        Optional<T> coerceR = coerceOptionalTo(source, targetType);
        if (coerceR.isPresent()) {
            return coerceR.get();
        }

        throw new CoerceCastException(String.format("Str source '%s' coerceTo target type '%s' failed.", source, targetType.getName()));
    }

    public static <T> Optional<T> coerceOptionalTo(String source, Class<T> targetType) {

        return null;
    }

    public static <T> T interpretTo(String source, Class<T> targetType) throws InterpretCastException {
        Optional<T> interpretR = interpretOptionalTo(source, targetType);
        if (interpretR.isPresent()) {
            return interpretR.get();
        }

        throw new InterpretCastException(String.format("Str source '%s' interpretTo target type '%s' failed.", source, targetType.getName()));
    }

    public static <T> Optional<T> interpretOptionalTo(String source, Class<T> targetType) {
        return null;
    }

    public static <T> T coerceOrInterpretTo(String source, Class<T> targetType) throws InterpretCastException {
        Optional<T> result = coerceOrInterpretOptionalTo(source, targetType);
        if (result.isPresent()) {
            return result.get();
        }

        throw new InterpretCastException(String.format("Str source '%s' coerceOrInterpretTo target type '%s' failed.", source, targetType.getName()));
    }

    public static <T> Optional<T> coerceOrInterpretOptionalTo(String source, Class<T> targetType) {
        Optional<T> coerceR = coerceOptionalTo(source, targetType);
        if (coerceR.isPresent()) {
            return coerceR;
        }

        return interpretOptionalTo(source, targetType);
    }
}
