    public void shouldThrowIllegalStateExceptionOnScheduleIfCurrentNodeIsNull() {
        task.schedule(1, PunctuationType.STREAM_TIME, new Punctuator() {
            @Override
            public void punctuate(long timestamp) {
                // no-op
            }
        });
    }