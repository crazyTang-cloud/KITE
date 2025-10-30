    public CloseableIterator<Record> streamingIterator() {
        if (isCompressed())
            return compressedIterator();
        else
            return uncompressedIterator();
    }