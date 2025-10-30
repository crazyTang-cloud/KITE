    public void advanceWallClockTime(final long advanceMs) {
        mockWallClockTime.sleep(advanceMs);
        if (task != null) {
            task.maybePunctuateSystemTime();
            task.commit();
        }
        captureOutputRecords();
    }