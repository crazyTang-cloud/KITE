	public void testIncomplete() throws IOException, StructureException {
		Structure s1 = cache.getStructure("1w0p");
		Structure s2 = cache.getStructure("1qdm");
		ProteinSequence seq1 = new ProteinSequence("GWGG----SEL--YRRNTSLNS--QQDW-------QSNAKIRIVDGAA-----NQIQ");
		ProteinSequence seq2 = new ProteinSequence("WMQNQLAQNKT--QDLILDYVNQLCNRL---PSPMESAV----DCGSLGSMPDIEFT");
		FastaAFPChainConverter conv = new FastaAFPChainConverter(true);
		AFPChain afpChain = conv.fastaToAfpChain(seq1, seq2, s1, s2);
		String xml = AFPChainXMLConverter.toXML(afpChain);
		System.out.println(xml);
	}