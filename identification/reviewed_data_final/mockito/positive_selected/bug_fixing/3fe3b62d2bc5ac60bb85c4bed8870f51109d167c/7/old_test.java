    public void should_get_handler() {
        List<?> mock = Mockito.mock(List.class);
        assertNotNull(mockUtil.getMockHandler(mock));
    }