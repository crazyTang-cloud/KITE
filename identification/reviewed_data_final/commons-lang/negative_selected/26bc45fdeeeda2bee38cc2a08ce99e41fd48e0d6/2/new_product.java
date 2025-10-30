    public static <I1, I2, O> BiFunction<I1, I2, O> asBiFunction(FailableBiFunction<I1, I2, O, ?> pFunction) {
        return (pInput1, pInput2) -> {
            try {
                return pFunction.apply(pInput1, pInput2);
            } catch (Throwable t) {
                throw rethrow(t);
            }
        };
    }