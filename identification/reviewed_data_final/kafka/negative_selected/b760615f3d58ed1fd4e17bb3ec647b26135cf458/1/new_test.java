    public void testConfigNoTargetType() {
        TimestampConverter<SourceRecord> xform = new TimestampConverter.Value<>();
        xform.configure(Collections.<String, String>emptyMap());
    }