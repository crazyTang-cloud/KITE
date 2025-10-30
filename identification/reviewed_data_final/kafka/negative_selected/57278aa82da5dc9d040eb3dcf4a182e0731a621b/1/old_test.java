    public void shouldCallRestoreOnRestoreCallback() throws Exception {
        restorer.restore(new byte[0], new byte[0]);
        assertThat(callback.restoreCount, equalTo(1));
    }