    public void testGetFileExtensions() {
        System.out.println("getFileExtensions");
        BlastXMLParser instance = new BlastXMLParser();
        List<String> result = instance.getFileExtensions();
        assertTrue(result.contains("blastxml"));
    }