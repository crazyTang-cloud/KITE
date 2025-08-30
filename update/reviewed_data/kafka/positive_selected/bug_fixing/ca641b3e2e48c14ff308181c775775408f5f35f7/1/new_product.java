    public static SessionWindows with(final Duration inactivityGap) {
        ApiUtils.validateMillisecondDuration(inactivityGap, "inactivityGap");
        return with(inactivityGap.toMillis());
    }