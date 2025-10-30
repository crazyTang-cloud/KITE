    void checkDeletedShouldReturnFalseWhenTableDoesntContainBothMailQueueAndMailKey() {
        testee.markAsDeleted(OUT_GOING_2, EN_QUEUE_ID_2).block();

        Boolean isDeleted = testee
            .isDeleted(OUT_GOING_1, EN_QUEUE_ID_1)
            .block();

        assertThat(isDeleted).isFalse();
    }