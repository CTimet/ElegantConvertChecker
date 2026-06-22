package io.github.ctimetbukii.elegantconvertchecker;

public class ConvertChecker {
    /**
     * <p> Check if the source can be converted strictly to the targetType. For example: </p>
     * <code>isConvertable("123", Integer.class)</code> returns true. <br/>
     * <code>isConvertable("123.12", Float.class)</code> returns true. <br/>
     * <code>isConvertable("123.13324234234", Double.class)</code> returns true. <br/>
     * <code>isConvertable("123.13324234234", Float.class)</code> returns false because of truncation.
     * <code>isConvertable("true", Boolean.class)</code> returns true.<br/>
     * <code>isConvertable("True", Boolean.class)</code> returns false because we do not use 'True' in Java code.
     *
     * @param source original str.
     * @param targetType target convert type
     * @return boolean
     */
    public static boolean isConvertable(String source, Class<?> targetType) {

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
     * returns true because 'T', 't', 'y', 'Y', '1' can be seen as 'true', while the 'F', 'f', 'n', '0' can be seen as 'false'.
     * 
     * @param source original str.
     * @param targetType target convert type
     * @return boolean
     */
    public static boolean isInterpretable(String source, Class<?> targetType) {
        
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
