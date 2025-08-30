    public boolean hasRoomFor(long timestamp, byte[] key, byte[] value) {
        if (isFull())
            return false;

        final int recordSize;
        if (magic < RecordBatch.MAGIC_VALUE_V2) {
            recordSize = Records.LOG_OVERHEAD + LegacyRecord.recordSize(magic, key, value);
        } else {
            int nextOffsetDelta = lastOffset == null ? 0 : (int) (lastOffset - baseOffset + 1);
            long timestampDelta = baseTimestamp == null ? 0 : timestamp - baseTimestamp;
            recordSize = DefaultRecord.sizeInBytes(nextOffsetDelta, timestampDelta, key, value);
        }

        return numRecords == 0 ?
                this.initialCapacity >= recordSize :
                this.writeLimit >= estimatedBytesWritten() + recordSize;
    }