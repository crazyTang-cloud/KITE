    public synchronized void setInvokers(BitList<Invoker<T>> invokers, Runnable switchAction) {
        // 1. switch to backup chain
        currentChain = backupChain;

        // 2. wait main chain to finish routing
        waitChain(mainChain);

        // 3. notify main chain
        mainChain.setInvokers(invokers);

        // 4. let `route` method check if the invokers are updated
        notifyingInvokers.set(invokers);

        // 5. switch in directory
        switchAction.run();

        // 6. wait
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // 7. switch chain
        switchToMainChain();

        // 8. clean up `route` method wait
        notifyingInvokers.set(null);

        // 10. wait backup chain
        waitChain(backupChain);

        // 11. notify backup chain
        backupChain.setInvokers(invokers);
    }