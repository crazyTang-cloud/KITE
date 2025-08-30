    public void cantSubscribePatternAndTopic() {
        state.subscribe(Pattern.compile(".*"), listener);
        state.subscribe(Arrays.asList("test"), mockSubscriptionListener);
    }