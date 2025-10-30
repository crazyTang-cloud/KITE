    public void testBuildMissingSequence()
    {
        try
        {
            FastqBuilder fastqBuilder = new FastqBuilder()
                .withDescription("description")
                .withQuality("quality_")
                .withVariant(FastqVariant.FASTQ_SOLEXA);

            fastqBuilder.build();
            fail("build missing sequence expected IllegalStateException");
        }
        catch (IllegalStateException e)
        {
            // expected
        }
    }