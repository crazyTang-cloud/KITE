    public void builderShouldThrowWhenPositionIsNegative() {
        GetMessageListRequest.builder().position(-1L).build();
    }