    public void testValidCharacters() throws IOException {
        assertFalse(subject.translate(0xd7ff, writer));
        assertFalse(subject.translate(0xe000, writer));
        assertEquals(0, writer.size());
    }