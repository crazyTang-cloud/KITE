	public static List<Subunit> extractSubunits(Structure structure,
			SubunitClustererParameters params) {

		// The extracted subunit container
		List<Subunit> subunits = new ArrayList<Subunit>();

		// Biological assemblies require all models
		int models = 1;
		if (structure.isBiologicalAssembly())
			models = structure.nrModels();

		logger.info("Protein models used in calculation: " + models);

		for (int i = 0; i < models; i++) {
			for (Chain c : structure.getChains(i)) {

				// Only take protein chains
				if (StructureTools.isProtein(c)) {
					Atom[] ca = StructureTools.getRepresentativeAtomArray(c);
					logger.info("Chain " + c.getId() + "; CA Atoms: "
							+ ca.length + "; SEQRES: " + c.getSeqResSequence());
					subunits.add(new Subunit(ca, c.getName(), null, structure));

				}
			}
		}

		// Calculate the minimum length of a Subunit
		int minLen = calcAdjustedMinimumSequenceLength(subunits,
				params.getAbsoluteMinimumSequenceLength(),
				params.getMinimumSequenceLengthFraction(),
				params.getMinimumSequenceLength());
		logger.info("Adjusted minimum sequence length: " + minLen);

		// Filter out short Subunits
		for (int s = subunits.size() - 1; s >= 0; s--) {
			if (subunits.get(s).size() < minLen)
				subunits.remove(s);
		}

		return subunits;
	}