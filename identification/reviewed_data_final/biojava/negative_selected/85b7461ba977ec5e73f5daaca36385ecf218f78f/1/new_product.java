	public AFPChain alignOptimal(Atom[] ca1, Atom[] ca2, Object param, AFPChain[] alignments)
	throws StructureException
	{
		long startTime = System.currentTimeMillis();
		
		if(alignments != null && alignments.length != ca2.length) {
			throw new IllegalArgumentException("scores param should have same length as ca2");
		}
		
		AFPChain unaligned = super.align(ca1, ca2, param);
		AFPChain bestAlignment = unaligned;
		
		if(debug) {
			// print progress bar header
			System.out.print("|");
			for(int cp=1;cp<ca2.length-1;cp++) {
				System.out.print("=");
			}
			System.out.println("|");
			System.out.print(".");
		}

		if(alignments != null) {
			alignments[0] = unaligned;
		}
		
		for(int cp=1;cp<ca2.length;cp++) {
			// clone ca2 to prevent side effects from propegating
			Atom[] ca2p = StructureTools.cloneAtomArray(ca2);

			//permute one each time. Alters ca2p as a side effect
			AFPChain currentAlignment = alignPermuted(ca1,ca2p,param,cp);
			
			// increment progress bar
			if(debug) System.out.print(".");
			
			// fix up names, since cloning ca2 wipes it
			
			if (ca2.length!=0 && ca2[0].getGroup().getChain()!=null && ca2[0].getGroup().getChain().getParent()!=null) {
				currentAlignment.setName2(ca2[0].getGroup().getChain().getParent().getName()+" CP="+cp);
			}
			
			double currentScore = currentAlignment.getAlignScore();
			
			if(alignments != null) {
				alignments[cp] = currentAlignment;
			}
			
			if(currentScore>bestAlignment.getAlignScore()) {
				bestAlignment = currentAlignment;
			}
		}
		if(debug) {
			long elapsedTime = System.currentTimeMillis()-startTime;
			System.out.println();
			System.out.format("%d alignments took %.4f s (%.1f ms avg)\n",
					ca2.length, elapsedTime/1000., (double)elapsedTime/ca2.length);
		}

		
		return bestAlignment;
		
	}