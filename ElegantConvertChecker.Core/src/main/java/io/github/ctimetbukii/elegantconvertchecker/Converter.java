package io.github.ctimetbukii.elegantconvertchecker;

public class Converter {
    /**
     * <p>Convert strictly the source str to the target type. For example: </p>
     * <code>convertTo("123", Integer.class)</code> returns 123. <br/>
     * <code>convertTo("123", Float.class)</code> returns null because 123 is not a float type.<br/>
     * <code>convertTo("true", Boolean.class)</code> returns true.<br/>
     * <code>convertTo("True", Boolean.class)</code> returns false.
     *
     * @param source source str
     * @param targetType target convert type class
     * @return converted result. If conversion fails, it will return null.
     * @param <T> target type
     */
    public static <T> T convertTo(String source, Class<T> targetType) {
        if (ConvertChecker.isConvertable(source, targetType)) {

        }

        return null;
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
    public static <T> T coerceTo(String source, Class<T> targetType) {
        if (ConvertChecker.isCoercible(source, targetType)) {

        }

        return null;
    }

    public static <T> T interpretTo(String source, Class<T> targetType) {
        if (ConvertChecker.isInterpretable(source, targetType)) {

        }

        return null;
    }

    public static <T> T coerceOrInterpretTo(String source, Class<T> targetType) {
        T result = coerceTo(source, targetType);
        if (result != null) {
            return result;
        }

        return interpretTo(source, targetType);
    }
}
