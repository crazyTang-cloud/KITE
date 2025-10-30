    void checkDeletedShouldReturnFalseWhenTableDoesntContainBothMailQueueAndMailKey() {
        testee.markAsDeleted(OUT_GOING_2, MAIL_KEY_2).block();

        Boolean isDeleted = testee
            .isDeleted(OUT_GOING_1, MAIL_KEY_1)
            .block();

        assertThat(isDeleted).isFalse();
    }