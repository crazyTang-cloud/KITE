    public static <I1, I2, O> BiFunction<I1, I2, O> asBiFunction(final FailableBiFunction<I1, I2, O, ?> pFunction) {
        return (pInput1, pInput2) -> apply(pFunction, pInput1, pInput2);
    }