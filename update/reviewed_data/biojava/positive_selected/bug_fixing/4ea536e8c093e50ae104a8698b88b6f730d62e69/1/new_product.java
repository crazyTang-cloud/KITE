	public static AFPChain cpFastaToAfpChain(ProteinSequence sequence, ProteinSequence second, Structure structure, int cpSite)
			throws StructureException {

		cpSite = -cpSite;
		
		if (structure == null) {
			throw new IllegalArgumentException("The structure is null");
		}

		if (sequence == null) {
			throw new IllegalArgumentException("The sequence is null");
		}

		// we need to find the ungapped CP site
		int gappedCpShift = 0;
		int ungappedCpShift = 0;
		while (ungappedCpShift < Math.abs(cpSite)) {
			char c;
			try {
				if (cpSite >= 0) {
					c = second.getSequenceAsString().charAt(gappedCpShift);
				} else {
					c = second.getSequenceAsString().charAt(sequence.getLength()-1 - gappedCpShift);
				}
			} catch (StringIndexOutOfBoundsException e) {
				throw new IllegalArgumentException("CP site of " + cpSite + " is wrong");
			}
			if (c != '-') {
				ungappedCpShift++;
			}
			gappedCpShift++;
		}

		Atom[] ca1 = StructureTools.getAtomCAArray(structure);
		Atom[] ca2 =  StructureTools.getAtomCAArray(structure); // can't use cloneCAArray because it doesn't set parent group.chain.structure

		ProteinSequence antipermuted = new ProteinSequence(SequenceTools.permuteCyclic(second.getSequenceAsString(), gappedCpShift));
		System.out.println(antipermuted);

		ResidueNumber[] residues = StructureSequenceMatcher.matchSequenceToStructure(sequence, structure);
		ResidueNumber[] antipermutedResidues = StructureSequenceMatcher.matchSequenceToStructure(antipermuted, structure);

		ResidueNumber[] nonpermutedResidues = new ResidueNumber[antipermutedResidues.length];
		SequenceTools.permuteCyclic(antipermutedResidues, nonpermutedResidues, -gappedCpShift);

		// nullify ResidueNumbers that have a lowercase sequence character
		if (sequence.getUserCollection() != null) {
			CasePreservingProteinSequenceCreator.setLowercaseToNull(sequence, residues);
		}
		if (second.getUserCollection() != null) {
			CasePreservingProteinSequenceCreator.setLowercaseToNull(second, nonpermutedResidues);
		}

				for (int i = 0; i < residues.length; i++) {
					if (residues[i] == null) {
						System.out.print("=");
					} else {
						System.out.print(sequence.getSequenceAsString().charAt(i));
					}
				}
				System.out.println();
				for (int i = 0; i < residues.length; i++) {
					if (nonpermutedResidues[i] == null) {
						System.out.print("=");
					} else {
						System.out.print(second.getSequenceAsString().charAt(i));
					}
				}
				System.out.println();

		return buildAlignment(ca1, ca2, residues, nonpermutedResidues);

	}