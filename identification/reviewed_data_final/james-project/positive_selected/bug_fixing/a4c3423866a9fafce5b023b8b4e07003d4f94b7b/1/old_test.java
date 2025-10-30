    void currentBucketShouldReturnBucketFormattedOnFirstDayOfMonth() {
        assertThat(new BucketNameGenerator(CLOCK).currentBucket())
            .isEqualTo(BucketName.of("deletedMessages-2007-12-01"));
    }