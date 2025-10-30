    public static void checkAreEqual(final HashFunctionIdentity a, final HashFunctionIdentity b) {
        if (!areEqual(a, b)) {
            throw new IllegalArgumentException(String.format("Hash functions are not equal: (%s) != (%s)",
                HashFunctionIdentity.asCommonString(a), HashFunctionIdentity.asCommonString(b)));
        }
    }