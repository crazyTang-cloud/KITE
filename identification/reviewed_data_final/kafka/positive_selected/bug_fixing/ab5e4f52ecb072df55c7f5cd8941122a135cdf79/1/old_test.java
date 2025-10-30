    public void shouldFailOnResetProducerForExactlyOnceAlpha() {
        final IllegalStateException thrown = assertThrows(
            IllegalStateException.class,
            () -> eosAlphaStreamsProducer.resetProducer(eosAlphaMockProducer)
        );

        assertThat(thrown.getMessage(), is("Exactly-once beta is not enabled [test]"));
    }