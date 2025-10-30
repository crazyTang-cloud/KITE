    boolean taskIsCaughtUpOnClient(final TaskId task, final ID client) {
        boolean hasNoCaughtUpClients = true;
        final SortedSet<RankedClient<ID>> rankedClients = statefulTasksToRankedCandidates.get(task);
        if (rankedClients == null) {
            return true;
        }
        for (final RankedClient<ID> rankedClient : rankedClients) {
            if (rankedClient.rank() <= 0L) {
                if (rankedClient.clientId().equals(client)) {
                    return true;
                } else {
                    hasNoCaughtUpClients = false;
                }
            }

            // If we haven't found our client yet, it must not be caught-up
            if (rankedClient.rank() > 0L) {
                break;
            }
        }
        return hasNoCaughtUpClients;
    }