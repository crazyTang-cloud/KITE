    public BucketName currentBucket() {
        ZonedDateTime now = ZonedDateTime.now(clock);
        int month = now.getMonthValue();
        int year = now.getYear();
        return BucketName.of(String.format("deletedMessages-%d-%02d-01", year, month));
    }