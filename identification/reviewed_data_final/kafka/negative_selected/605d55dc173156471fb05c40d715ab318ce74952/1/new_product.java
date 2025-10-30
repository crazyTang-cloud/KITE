    public synchronized void clean() {
        // remove task dirs
        try {
            cleanRemovedTasks(0, true);
        } catch (final Exception e) {
            // this is already logged within cleanRemovedTasks
            throw new StreamsException(e);
        }
        // remove global dir
        try {
            if (stateDir.exists()) {
                Utils.delete(globalStateDir().getAbsoluteFile());
            }
        } catch (final IOException e) {
            log.error("{} Failed to delete global state directory of {} due to an unexpected exception",
                appId, logPrefix(), e);
            throw new StreamsException(e);
        }
    }