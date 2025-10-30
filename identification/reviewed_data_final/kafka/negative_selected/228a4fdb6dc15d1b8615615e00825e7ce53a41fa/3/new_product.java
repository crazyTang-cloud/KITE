    public void run() {
        log.info("{} Starting", logPrefix);
        setState(State.RUNNING);
        boolean cleanRun = false;
        try {
            runLoop();
            cleanRun = true;
        } catch (final KafkaException e) {
            // just re-throw the exception as it should be logged already
            throw e;
        } catch (final Exception e) {
            // we have caught all Kafka related exceptions, and other runtime exceptions
            // should be due to user application errors
            log.error("{} Encountered the following error during processing:", logPrefix, e);
            throw e;
        } finally {
            shutdown(cleanRun);
        }
    }