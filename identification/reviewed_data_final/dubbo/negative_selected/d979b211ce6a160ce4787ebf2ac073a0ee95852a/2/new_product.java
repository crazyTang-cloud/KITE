    public static void removeServerContext() {
        RpcContextAttachment rpcContextAttachment = RpcContext.getServerContext();
        for (String key : rpcContextAttachment.attachments.keySet()) {
            rpcContextAttachment.remove(key);
        }
    }