    void findBrowseStartShouldReturnEmptyWhenTableDoesntContainQueueName() {
        testee.updateBrowseStart(OUT_GOING_1, NOW).block();

        Mono<Instant> firstEnqueuedItemFromQueue2 = testee.findBrowseStart(OUT_GOING_2);
        assertThat(firstEnqueuedItemFromQueue2.flux().collectList().block())
            .isEmpty();
    }