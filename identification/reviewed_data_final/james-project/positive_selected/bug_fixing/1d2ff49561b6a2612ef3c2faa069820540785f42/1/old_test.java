    void nextModSeqShouldIncrementValueByOne() throws Exception {
        int nbEntries = 100;
        long lastUid = modSeqProvider.highestModSeq(null, mailbox);
        LongStream.range(lastUid + 1, lastUid + nbEntries)
            .forEach(Throwing.longConsumer(value -> {
                long result = modSeqProvider.nextModSeq(null, mailbox);
                assertThat(value).isEqualTo(result);
            }));
    }