    public boolean run() {
        return messageDAOV1.readAll()
            .map(this::migrate)
            .reduce(true, (b1, b2) -> b1 && b2);
    }