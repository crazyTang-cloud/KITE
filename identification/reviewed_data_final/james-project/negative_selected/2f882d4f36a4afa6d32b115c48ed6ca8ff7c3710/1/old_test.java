    void hasEmptyNameInHierarchyShouldBeFalseIfSingleLevelPath() {
        assertThat(MailboxPath.forUser("user", "a")
            .hasEmptyNameInHierarchy('.'))
            .isFalse();
    }