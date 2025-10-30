    RecordCollector createRecordCollector() {
        return new RecordCollectorImpl(producer, id.toString());
    }