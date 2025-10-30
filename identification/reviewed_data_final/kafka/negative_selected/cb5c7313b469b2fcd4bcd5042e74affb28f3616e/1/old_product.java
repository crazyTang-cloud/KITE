    public void shutdown(final boolean clean) {
        final String shutdownType = clean ? "Clean" : "Unclean";
        log.debug(shutdownType + " shutdown of all active tasks" + "\n" +
                      "non-initialized tasks to close: {}" + "\n" +
                      "restoring tasks to close: {}" + "\n" +
                      "running tasks to close: {}" + "\n" +
                      "suspended tasks to close: {}",
            clean, created.keySet(), restoring.keySet(), running.keySet(), suspended.keySet());
        super.shutdown(clean);
    }