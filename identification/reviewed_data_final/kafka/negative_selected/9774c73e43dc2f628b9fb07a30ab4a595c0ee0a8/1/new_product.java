    public void prepareSuspend() {
        switch (state()) {
            case CREATED:
            case SUSPENDED:
                // do nothing
                log.trace("Skip prepare suspending since state is {}", state());

                break;

            case RESTORING:
                stateMgr.flush();
                log.info("Prepare suspending restoring");

                break;

            case RUNNING:
                closeTopology(true);

                stateMgr.flush();
                recordCollector.flush();

                log.info("Prepare suspending running");

                break;

            case CLOSED:
                throw new IllegalStateException("Illegal state " + state() + " while suspending active task " + id);

            default:
                throw new IllegalStateException("Unknown state " + state() + " while suspending active task " + id);
        }
    }