    public synchronized void setInvokers(BitList<Invoker<T>> invokers) {
        // 1. switch
        currentChain = backupChain;

        // 2. wait
        waitChain(mainChain);

        // 3. notify
        mainChain.setInvokers(invokers);

        // 4. switch back
        currentChain = mainChain;

        // 5. wait
        waitChain(backupChain);

        // 6. notify
        backupChain.setInvokers(invokers);
    }