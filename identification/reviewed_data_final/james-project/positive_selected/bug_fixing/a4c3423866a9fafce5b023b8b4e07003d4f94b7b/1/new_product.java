    BucketName currentBucket() {
        ZonedDateTime now = ZonedDateTime.now(clock);
        int month = now.getMonth().get(ChronoField.MONTH_OF_YEAR);
        int year = now.getYear();
        return BucketName.of(String.format(BUCKET_NAME_GENRATING_FORMAT, year, month));
    }