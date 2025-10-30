    public void forSeekableByteChannelsThrowsOnNullArg() {
        thrown.expect(NullPointerException.class);
        MultiReadOnlySeekableByteChannel.forSeekableByteChannels(null);
    }