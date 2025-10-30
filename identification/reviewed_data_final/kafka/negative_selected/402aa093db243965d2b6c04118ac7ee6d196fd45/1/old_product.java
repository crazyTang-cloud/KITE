    public void close(final Map<TopicPartition, Long> ackedOffsets) throws ProcessorStateException {
        RuntimeException firstException = null;
        // attempting to close the stores, just in case they
        // are not closed by a ProcessorNode yet
        if (!stores.isEmpty()) {
            log.debug("Closing its state manager and all the registered state stores");
            for (final Map.Entry<String, StateStore> entry : stores.entrySet()) {
                log.debug("Closing storage engine {}", entry.getKey());
                try {
                    entry.getValue().close();
                } catch (final Exception e) {
                    if (firstException == null) {
                        firstException = new ProcessorStateException(String.format("%sFailed to close state store %s", logPrefix, entry.getKey()), e);
                    }
                    log.error("Failed to close state store {}: ", entry.getKey(), e);
                }
            }

            if (ackedOffsets != null) {
                checkpoint(ackedOffsets);
            }

        }

        if (firstException != null) {
            throw firstException;
        }
    }