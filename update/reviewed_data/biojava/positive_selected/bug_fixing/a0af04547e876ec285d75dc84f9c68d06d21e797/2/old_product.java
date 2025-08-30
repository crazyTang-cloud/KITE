    public static DNASequence createDNASequenceWithErrorProbabilities(final Fastq fastq)
    {
        DNASequence sequence = createDNASequence(fastq);
        sequence.addFeature(1, sequence.getLength(), createErrorProbabilities(fastq));
        return sequence;
    }