    public static <I, O> Function<I, O> asFunction(FailableFunction<I, O, ?> pFunction) {
        return (pInput) -> apply(pFunction, pInput);
    }