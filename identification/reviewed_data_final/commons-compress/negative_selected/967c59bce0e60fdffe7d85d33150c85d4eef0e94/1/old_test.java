    public void shouldBeAbleToSetCompressionLevel() {
        final DeflateParameters p = new DeflateParameters();
        p.setCompressionLevel(5);
        Assert.assertEquals(5, p.getCompressionLevel());
    }