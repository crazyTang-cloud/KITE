    public void shouldNotBeAbleToSetCompressionLevelToANegativeValue() {
        final DeflateParameters p = new DeflateParameters();
        p.setCompressionLevel(-2);
    }