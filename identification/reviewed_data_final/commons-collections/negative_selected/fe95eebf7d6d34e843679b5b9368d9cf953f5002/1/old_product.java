    public static <I, O> Transformer<I, O> exceptionTransformer() {
        return ExceptionTransformer.<I, O>exceptionTransformer();
    }