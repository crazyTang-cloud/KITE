    public void testBuildMissingDescription()
    {
        try
        {
            FastqBuilder fastqBuilder = new FastqBuilder()
                .withSequence("sequence")
                .withQuality("quality_")
                .withVariant(FastqVariant.FASTQ_SOLEXA);

            fastqBuilder.build();
            fail("build missing description expected IllegalStateException");
        }
        catch (IllegalStateException e)
        {
            // expected
        }
    }