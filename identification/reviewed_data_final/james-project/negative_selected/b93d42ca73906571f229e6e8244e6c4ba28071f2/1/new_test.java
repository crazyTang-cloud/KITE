    public void activateShouldAllowRename() {
        activeScriptDAO.activate(USER, SCRIPT_NAME).join();

        activeScriptDAO.activate(USER, NEW_SCRIPT_NAME).join();

        Optional<ActiveScriptInfo> actual = activeScriptDAO.getActiveSctiptInfo(USER).join();
        assertThat(actual.isPresent()).isTrue();
        assertThat(actual.get().getName()).isEqualTo(NEW_SCRIPT_NAME);
    }