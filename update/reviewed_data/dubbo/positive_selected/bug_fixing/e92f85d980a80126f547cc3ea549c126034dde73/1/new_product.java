    public static void closeChannel(Channel channel, long timeout) {
        long deadline = timeout > 0 ? System.currentTimeMillis() + timeout : 0;
        for (Map.Entry<Long, Channel> entry : CHANNELS.entrySet()) {
            if (channel.equals(entry.getValue())) {
                DefaultFuture future = getFuture(entry.getKey());
                if (future != null && !future.isDone()) {
                    long restTime = deadline - System.currentTimeMillis();
                    if (restTime > 0) {
                        try {
                            future.get(restTime, TimeUnit.MILLISECONDS);
                        } catch (java.util.concurrent.TimeoutException ignore) {
                            logger.warn(PROTOCOL_TIMEOUT_SERVER, "", "",
                                "Trying to close channel " + channel + ", but response is not received in "
                                + timeout + "ms, and the request id is " + future.id);
                        } catch (Throwable ignore) {}
                    }
                    if (!future.isDone()) {
                        respInactive(channel, future);
                    }
                }
            }
        }
    }