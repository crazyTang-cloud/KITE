    public void should_get_mock_settings() {
        List<?> mock = Mockito.mock(List.class);
        assertNotNull(mockUtil.getMockSettings(mock));
    }