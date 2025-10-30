    public void register(final StateRestorer restorer) {
        if (restorer.offsetLimit() > 0) {
            restorer.setGlobalRestoreListener(stateRestoreListener);
            stateRestorers.put(restorer.partition(), restorer);
        }
    }