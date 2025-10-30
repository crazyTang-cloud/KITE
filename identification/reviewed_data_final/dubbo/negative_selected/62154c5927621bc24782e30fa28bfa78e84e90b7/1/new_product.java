    public ChannelFuture enqueue(QueuedCommand command) {
        if (!channel.isActive()) {
            return channel.newFailedFuture(new IOException("channel is closed"));
        }
        if (rst) {
            return channel.newFailedFuture(new IOException("channel has reset"));
        }
        ChannelPromise promise = command.promise();
        if (promise == null) {
            promise = channel.newPromise();
            command.promise(promise);
        }
        queue.add(command);
        scheduleFlush();
        return promise;
    }