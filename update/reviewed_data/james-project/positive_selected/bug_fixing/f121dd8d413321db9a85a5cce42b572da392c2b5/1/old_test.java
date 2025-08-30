    void markAsDeletedShouldWork() {
        Boolean isDeletedBeforeMark = testee
                .isDeleted(OUT_GOING_1, MAIL_KEY_1)
                .join();
        assertThat(isDeletedBeforeMark).isFalse();

        testee.markAsDeleted(OUT_GOING_1, MAIL_KEY_1).join();

        Boolean isDeletedAfterMark = testee
            .isDeleted(OUT_GOING_1, MAIL_KEY_1)
            .join();

        assertThat(isDeletedAfterMark).isTrue();
    }