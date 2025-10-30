    public static Long getInvocationId(Invocation inv) {
        String id = (String)inv.getAttachment(ID_KEY);
        return id == null ? null : new Long(id);
    }