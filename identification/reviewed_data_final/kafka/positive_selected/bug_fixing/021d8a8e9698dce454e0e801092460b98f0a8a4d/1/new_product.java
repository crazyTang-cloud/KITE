    public ConvertedRecords<? extends Records> downConvert(byte toMagic, long firstOffset, Time time) {
        List<? extends RecordBatch> batches = Utils.toList(batches().iterator());
        if (batches.isEmpty()) {
            // This indicates that the message is too large, which means that the buffer is not large
            // enough to hold a full record batch. We just return all the bytes in this instance.
            // Even though the record batch does not have the right format version, we expect old clients
            // to raise an error to the user after reading the record batch size and seeing that there
            // are not enough available bytes in the response to read it fully. Note that this is
            // only possible prior to KIP-74, after which the broker was changed to always return at least
            // one full record batch, even if it requires exceeding the max fetch size requested by the client.
            return new ConvertedRecords<>(this, RecordsProcessingStats.EMPTY);
        } else {
            return downConvert(batches, toMagic, firstOffset, time);
        }
    }