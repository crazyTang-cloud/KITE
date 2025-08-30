	public StructureInterfaceList getUniqueInterfaces(double cutoff) {	

		// TODO at the moment this can't reconstruct the full crystal of many virus entries in the PDB
		// since it doesn't take into account the MATRXn records 
		// (see http://www.wwpdb.org/documentation/format33/sect8.html#MTRIXn)
		
		StructureInterfaceList set = new StructureInterfaceList();
		
		// initialising the visited ArrayList for keeping track of symmetry redundancy
		initialiseVisited();
		
		
		
		// initialising debugging vars
		start = -1; 
		end = -1;
		trialCount = 0;
		skippedRedundant = 0;
		skippedAUsNoOverlap = 0;
		skippedChainsNoOverlap = 0;
		skippedSelfEquivalent = 0;
		
		bbGrid = new UnitCellBoundingBox(numOperatorsSg, numChainsAu);
		
		bbGrid.setOriginalAuBbs(pdb, INCLUDE_HETATOMS);		
		
		// we can always calculate contacts within AU (be it crystallographic or not)
		calcInterfacesWithinAu(set, cutoff);
		
		// this condition covers 3 cases:
		// a) entries with expMethod X-RAY/other diffraction and defined crystalCell (most usual case)
		// b) entries with expMethod null but defined crystalCell (e.g. PDB file with CRYST1 record but no expMethod annotation) 
		// c) entries with expMethod not X-RAY (e.g. NMR) and defined crystalCell (NMR entries do have a dummy CRYST1 record "1 1 1 90 90 90 P1")
		if (    pdb.getCrystallographicInfo()!=null && 
				pdb.getCrystallographicInfo().getCrystalCell()!=null && 
				pdb.isCrystallographic()) {
						

			// we can only do this for crystallographic structures
			calcInterfacesCrystal(set, cutoff);
			
			
			if (debug) {
				end = System.currentTimeMillis();
				System.out.println("\n"+trialCount+" chain-chain clash trials done. Time "+(end-start)/1000+"s");
				System.out.println("  skipped (not overlapping AUs)       : "+skippedAUsNoOverlap);
				System.out.println("  skipped (not overlapping chains)    : "+skippedChainsNoOverlap);
				System.out.println("  skipped (sym redundant op pairs)    : "+skippedRedundant);
				System.out.println("  skipped (sym redundant self op)     : "+skippedSelfEquivalent);

				System.out.println("Found "+set.size()+" interfaces.");
			}
		}
		
		return set;
	}