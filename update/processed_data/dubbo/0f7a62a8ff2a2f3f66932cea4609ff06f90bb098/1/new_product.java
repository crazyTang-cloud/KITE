    public void waitAndDrain(long deadline) throws InterruptedException {
        throwIfInterrupted();
        Runnable runnable = queue.poll();
        if (runnable == null) {
            waiter = Thread.currentThread();
            try {
                while ((runnable = queue.poll()) == null) {
                    long restTime = deadline - System.nanoTime();
                    if (restTime <= 0) {
                        return;
                    }
                    LockSupport.parkNanos(this, restTime);
                    throwIfInterrupted();
                }
            } finally {
                waiter = null;
            }
        }
        do {
            runnable.run();
        } while ((runnable = queue.poll()) != null);
    }