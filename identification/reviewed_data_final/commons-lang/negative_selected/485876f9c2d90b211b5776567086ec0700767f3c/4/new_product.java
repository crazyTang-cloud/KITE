    public static <I, O> Function<I, O> asFunction(final FailableFunction<I, O, ?> pFunction) {
        return (pInput) -> apply(pFunction, pInput);
    }