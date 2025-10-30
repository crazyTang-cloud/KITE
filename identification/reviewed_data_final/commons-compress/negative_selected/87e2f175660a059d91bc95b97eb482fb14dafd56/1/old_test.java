    public void testWriteFullyAt_whenPartial_thenFail() throws IOException {
        FileChannel channel = mock(FileChannel.class);

        when(channel.write((ByteBuffer) any(), eq(20L)))
                .thenAnswer(answer -> {
                    ((ByteBuffer) answer.getArgument(0)).position(3);
                    return 3;
                });
        when(channel.write((ByteBuffer) any(), eq(23L)))
                .thenAnswer(answer -> {
                    return 0;
                });
        assertThrows(IOException.class, () ->
                ZipIoUtil.writeFullyAt(channel, ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8)), 20));

        verify(channel, times(1))
                .write((ByteBuffer) any(), eq(20L));
        verify(channel, times(1))
                .write((ByteBuffer) any(), eq(23L));
        verify(channel, times(0))
                .write((ByteBuffer) any(), eq(25L));
    }