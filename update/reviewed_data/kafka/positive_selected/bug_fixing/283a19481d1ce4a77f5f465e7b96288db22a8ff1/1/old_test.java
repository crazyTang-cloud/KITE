    public void shouldProcessActiveTasks() {
        EasyMock.expect(active.process()).andReturn(10);
        replay();

        assertThat(taskManager.process(), equalTo(10));
        verify(active);
    }