    public void builderShouldThrowWhenPositionIsNegative() {
        GetMessageListRequest.builder().position(-1).build();
    }