    public void prepareSuspend() {
        if (state() == State.CREATED || state() == State.SUSPENDED) {
            // do nothing
            log.trace("Skip prepare suspending since state is {}", state());
        } else if (state() == State.RUNNING) {
            closeTopology(true);

            stateMgr.flush();
            recordCollector.flush();

            log.info("Prepare suspending running");
        } else if (state() == State.RESTORING) {
            stateMgr.flush();

            log.info("Prepare suspending restoring");
        } else {
            throw new IllegalStateException("Illegal state " + state() + " while suspending active task " + id);
        }
    }