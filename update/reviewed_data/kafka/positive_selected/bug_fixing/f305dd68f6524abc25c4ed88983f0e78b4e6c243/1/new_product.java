    RecordCollector createRecordCollector(final LogContext logContext) {
        return new RecordCollectorImpl(producer, id.toString(), logContext);
    }