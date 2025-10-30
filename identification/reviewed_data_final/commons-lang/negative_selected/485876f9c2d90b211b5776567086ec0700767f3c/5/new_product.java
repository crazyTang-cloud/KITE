    public static <I1, I2> BiConsumer<I1, I2> asBiConsumer(final FailableBiConsumer<I1, I2, ?> pConsumer) {
        return (pInput1, pInput2) -> accept(pConsumer, pInput1, pInput2);
    }