    public CompletableFuture<Optional<MailDTO>> read(MailRepositoryUrl url, MailKey key) {
        return executor.executeSingleRow(selectMail.bind()
            .setString(REPOSITORY_NAME, url.asString())
            .setString(MAIL_KEY, key.asString()))
            .thenApply(rowOptional -> rowOptional.map(this::toMail));
    }