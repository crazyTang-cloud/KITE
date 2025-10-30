    void currentBucketShouldReturnBucketFormattedOnFirstDayOfMonth() {
        assertThat(DEFAULT_GENERATOR.currentBucket())
            .isEqualTo(BucketName.of("deleted-messages-2007-12-01"));
    }