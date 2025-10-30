    public synchronized void close() {
        log.debug("Stopping Kafka Stream process");

        if (state == RUNNING) {
            // signal the threads to stop and wait
            for (final StreamThread thread : threads)
                thread.close();

            for (final StreamThread thread : threads) {
                try {
                    thread.join();
                } catch (final InterruptedException ex) {
                    Thread.interrupted();
                }
            }
        }

        if (state != STOPPED) {
            metrics.close();
            state = STOPPED;
            log.info("Stopped Kafka Stream process");
        }

    }