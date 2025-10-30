    public void register(final StateRestorer restorer) {
        if (restorer.offsetLimit() > 0) {
            stateRestorers.put(restorer.partition(), restorer);
        }
    }