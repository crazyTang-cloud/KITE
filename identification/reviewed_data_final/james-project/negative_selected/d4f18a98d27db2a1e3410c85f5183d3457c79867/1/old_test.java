    public void buildShouldThrowWhenProtocolIsNotGiven() {
        expectedException.expect(IllegalStateException.class);
        NettyServer.builder()
            .build();
    }