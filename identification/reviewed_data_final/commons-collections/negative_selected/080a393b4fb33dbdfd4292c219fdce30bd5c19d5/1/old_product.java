    public static void checkAreEqual(HashFunctionIdentity a, HashFunctionIdentity b) {
        if (!areEqual(a, b)) {
            throw new IllegalArgumentException(String.format("Hash functions are not equal: (%s) != (%s)",
                HashFunctionIdentity.asCommonString(a), HashFunctionIdentity.asCommonString(b)));
        }
    }