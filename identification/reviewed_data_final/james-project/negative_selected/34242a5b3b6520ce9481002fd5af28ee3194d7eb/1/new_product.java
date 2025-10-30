    public static MessageId of(String id) {
        Triplet<String, String, String> parts = Triplet.fromIterable(Splitter.on(SEPARATOR).split(id));
        return new MessageId(parts.getValue0(), parts.getValue1(), MessageUid.of(Long.valueOf(parts.getValue2())));
    }