	public static List<String> getReplacement(String oldPdbId, boolean recurse, boolean includeObsolete) {
		List<Map<String,String>> attrList = getStatusIdRecords(new String[] {oldPdbId});
		//Expect a single record
		if(attrList == null || attrList.size() != 1) {
			System.err.println("Error getting Status for "+oldPdbId+" from the PDB website.");
			return null;
		}
		
		Map<String,String> attrs = attrList.get(0);
		
		//Check that the record matches pdbId
		String id = attrs.get("structureId");
		if(id == null || !id.equalsIgnoreCase(oldPdbId)) {
			System.err.println("Error: Results returned from the query don't match "+oldPdbId);
			return null;
		}
		
		//Check that the status is given
		String statusStr = attrs.get("status");
		if(statusStr == null ) {
			System.err.println("Error: No status returned for "+oldPdbId);
			return null;
		}
		
		Status status = Status.fromString(statusStr);
		if(status == null ) {
			System.err.println("Error: Unknown status '"+statusStr+"'");
			return null;
		}
		
		// If we're current, just return
		LinkedList<String> results = new LinkedList<String>();
		switch(status) {
			case CURRENT:
				results.add(oldPdbId);
				return results;
			case OBSOLETE: {
				String replacementStr = attrs.get("replacedBy");
				if(replacementStr == null) {
					System.err.format("Error: %s is OBSOLETE but lacks a replacedBy attribute.\n",oldPdbId);
					return null;
				}
				replacementStr = replacementStr.toUpperCase();
				//include this result
				if(includeObsolete) {
					results.add(oldPdbId);
				}
				// Some PDBs are not replaced.
				if(replacementStr.equals("NONE")) {
					return results; //empty
				}
				
				String[] replacements = replacementStr.split(" ");
				Arrays.sort(replacements, new Comparator<String>() {
					public int compare(String o1, String o2) {
						return o2.compareToIgnoreCase(o1);
					}
				});
				for(String replacement : replacements) {

					// Return the replacement.
					if(recurse) {
						List<String> others = PDBStatus.getReplacement(replacement, recurse, includeObsolete);
						mergeReversed(results,others);
					}
					else {
						if(includeObsolete) {
							mergeReversed(results,Arrays.asList(replacement));
						} else {
							// check status of replacement
							Status replacementStatus = getStatus(replacement);
							switch(replacementStatus) {
							case OBSOLETE:
								//ignore obsolete
								break;
							case CURRENT:
							default:
								// include it
								mergeReversed(results,Arrays.asList(replacement));
							}
						}
					}
				}
				
				
				return results;
			}
			case UNKNOWN:
				return null;
			default: { //TODO handle other cases explicitly. They might have other syntax than "replacedBy"
				String replacementStr = attrs.get("replacedBy");
				
				if(replacementStr == null) {
					// If no "replacedBy" attribute, treat like we're current
					// TODO is this correct?
					results.add(oldPdbId);
					return results;
				}

				replacementStr = replacementStr.toUpperCase();
				// Some PDBs are not replaced.
				if(replacementStr.equals("NONE")) {
					return null;
				}
				
				
				//include this result, since it's not obsolete
				results.add(oldPdbId);
				
				String[] replacements = replacementStr.split(" ");
				Arrays.sort(replacements, new Comparator<String>() {
					public int compare(String o1, String o2) {
						return o2.compareToIgnoreCase(o1);
					}
				});
				for(String replacement : replacements) {

					// Return the replacement.
					if(recurse) {
						List<String> others = PDBStatus.getReplacement(replacement, recurse, includeObsolete);
						mergeReversed(results,others);
					}
					else {
						mergeReversed(results,Arrays.asList(replacement));
					}
				}
				
				
				return results;
			}
		}
	}