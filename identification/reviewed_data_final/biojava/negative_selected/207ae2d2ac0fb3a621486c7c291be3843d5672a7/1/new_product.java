	public Structure getStructure(String name) throws IOException, StructureException {

		if (name.length() < 4) {
			throw new IllegalArgumentException("Can't interpret IDs that are shorter than 4 characters!");
		}

		Structure n = null;

		boolean useChainNr = false;
		boolean useDomainInfo = false;
		String range = null;
		int chainNr = -1;

		try {

			StructureName structureName = new StructureName(name);

			String pdbId = null;
			String chainId = null;

			if (name.length() == 4) {

				pdbId = name;
				Structure s;
				if (useMmCif) {
					s = loadStructureFromCifByPdbId(pdbId);
				} else {
					s = loadStructureFromPdbByPdbId(pdbId);
				}
				return s;
			} else if (structureName.isScopName()) {

				// return based on SCOP domain ID
				return getStructureFromSCOPDomain(name);
			} else if (structureName.isCathID()) {
				return getStructureForCathDomain(structureName, CathFactory.getCathDatabase());
			} else if (name.length() == 6) {
				// name is PDB.CHAINID style (e.g. 4hhb.A)

				pdbId = name.substring(0, 4);
				if (name.substring(4, 5).equals(CHAIN_SPLIT_SYMBOL)) {
					chainId = name.substring(5, 6);
				} else if (name.substring(4, 5).equals(CHAIN_NR_SYMBOL)) {

					useChainNr = true;
					chainNr = Integer.parseInt(name.substring(5, 6));
				}

			} else if (name.startsWith("file:/") || name.startsWith("http:/")) {

				// this is a URL
				try {

					URL url = new URL(name);

					return getStructureFromURL(url);

				} catch (Exception e) {
					e.printStackTrace();
					return null;
				}

			} else if (structureName.isPDPDomain()) {

				// this is a PDP domain definition

				try {
					return getPDPStructure(name);
				} catch (Exception e) {
					e.printStackTrace();
					return null;
				}
			} else if (name.startsWith(BIOL_ASSEMBLY_IDENTIFIER)) {

				try {

					return getBioAssembly(name);

				} catch (Exception e) {
					e.printStackTrace();
					return null;
				}
			} else if (name.length() > 6 && !name.startsWith(PDP_DOMAIN_IDENTIFIER)
					&& (name.contains(CHAIN_NR_SYMBOL) || name.contains(UNDERSCORE))
					&& !(name.startsWith("file:/") || name.startsWith("http:/"))

			) {

				// this is a name + range

				pdbId = name.substring(0, 4);
				// this ID has domain split information...
				useDomainInfo = true;
				range = name.substring(5);

			}

			// System.out.println("got: >" + name + "< " + pdbId + " " + chainId + " useChainNr:" + useChainNr + " "
			// +chainNr + " useDomainInfo:" + useDomainInfo + " " + range);

			if (pdbId == null) {

				return null;
			}

			while (checkLoading(pdbId)) {
				// waiting for loading to be finished...

				try {
					Thread.sleep(100);
				} catch (InterruptedException e) {
					System.err.println(e.getMessage());
				}

			}

			// long start = System.currentTimeMillis();

			Structure s;
			if (useMmCif) {
				s = loadStructureFromCifByPdbId(pdbId);
			} else {
				s = loadStructureFromPdbByPdbId(pdbId);
			}

			// long end = System.currentTimeMillis();
			// System.out.println("time to load " + pdbId + " " + (end-start) + "\t  size :" +
			// StructureTools.getNrAtoms(s) + "\t cached: " + cache.size());

			if (chainId == null && chainNr < 0 && range == null) {
				// we only want the 1st model in this case
				n = StructureTools.getReducedStructure(s, -1);
			} else {

				if (useChainNr) {
					// System.out.println("using ChainNr");
					n = StructureTools.getReducedStructure(s, chainNr);
				} else if (useDomainInfo) {
					// System.out.println("calling getSubRanges");
					n = StructureTools.getSubRanges(s, range);
				} else {
					// System.out.println("reducing Chain Id " + chainId);
					n = StructureTools.getReducedStructure(s, chainId);
				}
			}

		} catch (Exception e) {
			System.err.println("problem loading:" + name);
			e.printStackTrace();

			throw new StructureException(e.getMessage() + " while parsing " + name, e);

		}

		n.setName(name);
		return n;

	}