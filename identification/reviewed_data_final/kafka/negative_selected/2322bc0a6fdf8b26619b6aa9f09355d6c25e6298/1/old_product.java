    public long lagFor(final TaskId task) {
        final Long totalLag = taskLagTotals.get(task);

        if (totalLag == null) {
            throw new IllegalStateException("Tried to lookup lag for unknown task " + task);
        } else {
            return totalLag;
        }
    }