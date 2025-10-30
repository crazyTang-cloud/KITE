    public void testCreateQualityScores()
    {
        Fastq fastq = builder.build();
        QualityFeature qualityScores = FastqTools.createQualityScores(fastq);
        assertNotNull(qualityScores);
        assertEquals(fastq.getSequence().length(), qualityScores.getQualities().size());
    }