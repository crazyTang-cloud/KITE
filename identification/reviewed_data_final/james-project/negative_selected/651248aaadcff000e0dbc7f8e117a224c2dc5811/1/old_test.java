        void zipShouldStopLoadingResourcesWhenGettingException() throws Exception {
            doThrow(new IOException("mocked exception")).when(zipper).createEntry(any(), any());
            DeletedMessageContentLoader contentLoader = spy(new DeletedMessageContentLoader() {
                // lambdas are final and thus can't be spied
                @Override
                public Optional<InputStream> load(DeletedMessage deletedMessage) {
                    return Optional.of(new ByteArrayInputStream(CONTENT));
                }
            });

            try {
                zipper.zip(contentLoader, Stream.of(DELETED_MESSAGE, DELETED_MESSAGE_2), new ByteArrayOutputStream());
            } catch (Exception e) {
                // ignored
            }

            verify(contentLoader, times(1)).load(any());
        }