    public void testBuildNonMatchingSequenceQualityScoreLengths0()
    {
        try
        {
            FastqBuilder fastqBuilder = new FastqBuilder()
                .withDescription("description")
                .withSequence("01234")
                .withQuality("0123")
                .withVariant(FastqVariant.FASTQ_SOLEXA);

            fastqBuilder.build();
            fail("build sequence length > quality length expected IllegalStateException");
        }
        catch (IllegalStateException e)
        {
            // expected
        }
    }