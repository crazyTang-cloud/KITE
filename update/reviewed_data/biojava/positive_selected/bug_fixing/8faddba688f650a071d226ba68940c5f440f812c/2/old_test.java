    public void testCreateErrorProbabilities()
    {
        Fastq fastq = builder.build();
        QuantityFeature errorProbabilities = FastqTools.createErrorProbabilities(fastq);
        assertNotNull(errorProbabilities);
        assertEquals(fastq.getSequence().length(), errorProbabilities.getQuantities().size());
    }