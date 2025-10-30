    void markAsDeletedShouldWork() {
        Boolean isDeletedBeforeMark = testee
                .isDeleted(OUT_GOING_1, EN_QUEUE_ID_1)
                .block();
        assertThat(isDeletedBeforeMark).isFalse();

        testee.markAsDeleted(OUT_GOING_1, EN_QUEUE_ID_1).block();

        Boolean isDeletedAfterMark = testee
            .isDeleted(OUT_GOING_1, EN_QUEUE_ID_1)
            .block();

        assertThat(isDeletedAfterMark).isTrue();
    }