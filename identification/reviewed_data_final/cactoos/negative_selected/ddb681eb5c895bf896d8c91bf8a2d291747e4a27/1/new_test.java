    void testSkippingMoreThanTotal() throws Exception {
        final HeadInputStream stream = new HeadInputStream(
            new InputOf("testSkippingMoreThanTotal").stream(),
            5
        );
        final long skipped = stream.skip(7L);
        new Assertion<>(
            "Incorrect number of bytes skipped",
            skipped,
            new IsEqual<>(5L)
        ).affirm();
        final String input = new TextOf(stream).asString();
        new Assertion<>(
            "The result text wasn't empty",
            new TextOf(input),
            new IsText("")
        ).affirm();
    }