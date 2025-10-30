    public void shouldExtractWindowFromBinary() {
        final Bytes serialized = WindowKeySchema.toStoreKeyBinary(windowedKey, 0, stateSerdes);
        assertEquals(window, WindowKeySchema.extractStoreWindow(serialized.get(), endTime - startTime));
    }