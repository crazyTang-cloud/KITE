    StreamsProducer streamsProducerForTask(final TaskId taskId) {
        if (processingMode != StreamThread.ProcessingMode.EXACTLY_ONCE_ALPHA) {
            throw new IllegalStateException("Producer per thread is used");
        }

        final StreamsProducer taskProducer = taskProducers.get(taskId);
        if (taskProducer == null) {
            throw new IllegalStateException("Unknown TaskId: " + taskId);
        }
        return taskProducer;
    }