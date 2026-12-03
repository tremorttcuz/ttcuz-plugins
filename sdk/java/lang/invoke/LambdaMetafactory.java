package java.lang.invoke;

/**
 * Compile-time only: the class the Java compiler names when it turns a lambda into code. Android's android.jar does
 * not have it, so the editor's compiler (ECJ) refused every lambda. D8 rewrites each lambda into a small class of its
 * own when it makes the dex, so nothing here is ever called on the phone.
 */
public final class LambdaMetafactory {
    private LambdaMetafactory() {}

    public static CallSite metafactory(MethodHandles.Lookup caller, String name, MethodType type, MethodType samType,
                                       MethodHandle implementation, MethodType instantiatedType) throws LambdaConversionException {
        throw new UnsupportedOperationException("desugared by D8");
    }

    public static CallSite altMetafactory(MethodHandles.Lookup caller, String name, MethodType type, Object... arguments)
            throws LambdaConversionException {
        throw new UnsupportedOperationException("desugared by D8");
    }
}
