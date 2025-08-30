    public void buildNewSubjectShouldReplaceSubjectWhenPrefixIsEmpty() throws Exception {
        String prefix = "";
        String originalSubject = "original subject";
        String subject = "new subject";
        Optional<String> newSubject = MimeMessageModifier.buildNewSubject(prefix, originalSubject, subject);

        assertThat(newSubject.get()).isEqualTo(subject);
    }