    RecordCollector createRecordCollector(final LogContext logContext,
                                          final ProductionExceptionHandler productionExceptionHandler) {
        return new RecordCollectorImpl(producer, id.toString(), logContext, productionExceptionHandler);
    }