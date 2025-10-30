    public String topic() {
        if (recordContext == null) {
            throw new IllegalStateException("This should not happen as topic() should only be called while a record is processed");
        }

        final String topic = recordContext.topic();

        if (NONEXIST_TOPIC.equals(topic)) {
            return null;
        }

        return topic;
    }