    public static <I, O> Function<I, O> asFunction(FailableFunction<I, O, ?> pFunction) {
        return (pInput) -> {
            try {
                return pFunction.apply(pInput);
            } catch (Throwable t) {
                throw rethrow(t);
            }
        };
    }