    public void shouldHandleDeletesAndPutbackOnRestoreAll() throws Exception {
        final List<KeyValue<byte[], byte[]>> entries = new ArrayList<>();
        entries.add(new KeyValue<>("1".getBytes("UTF-8"), "a".getBytes("UTF-8")));
        entries.add(new KeyValue<>("2".getBytes("UTF-8"), "b".getBytes("UTF-8")));
        // this will be deleted
        entries.add(new KeyValue<>("1".getBytes("UTF-8"), (byte[]) null));
        entries.add(new KeyValue<>("3".getBytes("UTF-8"), "c".getBytes("UTF-8")));
        // this will restore key "1" as WriteBatch applies updates in order
        entries.add(new KeyValue<>("1".getBytes("UTF-8"), "restored".getBytes("UTF-8")));

        subject.init(context, subject);
        context.restore(subject.name(), entries);

        final KeyValueIterator<String, String> iterator = subject.all();
        final Set<String> keys = new HashSet<>();

        while (iterator.hasNext()) {
            keys.add(iterator.next().key);
        }

        assertThat(keys, equalTo(Utils.mkSet("1", "2", "3")));

        assertEquals(subject.get("1"), "restored");
        assertEquals(subject.get("2"), "b");
        assertEquals(subject.get("3"), "c");
    }