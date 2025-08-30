    void findBrowseStartShouldReturnInstantWhenTableContainsQueueName() {
        testee.updateBrowseStart(OUT_GOING_1, NOW).join();
        testee.updateBrowseStart(OUT_GOING_2, NOW).join();

        Optional<Instant> firstEnqueuedItemFromQueue2 = testee.findBrowseStart(OUT_GOING_2).join();
        assertThat(firstEnqueuedItemFromQueue2)
            .isNotEmpty();
    }