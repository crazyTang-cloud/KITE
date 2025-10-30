	public static String getReplacement(String oldPdbId, boolean recurse) {
		List<Map<String,String>> attrList = getStatusIdRecords(new String[] {oldPdbId});
		//Expect a single record
		if(attrList == null || attrList.size() != 1) {
			System.err.println("Error getting Status for "+oldPdbId+" from the PDB website.");
			return null;
		}
		
		Map<String,String> attrs = attrList.get(0);
		
		//Check that the record matches pdbId
		String id = attrs.get("structureId");
		if(id == null || !id.equals(oldPdbId)) {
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
		switch(status) {
			case CURRENT:
				return oldPdbId;
			case OBSOLETE: {
				String replacement = attrs.get("replacedBy");
				if(replacement == null) {
					System.err.format("Error: %s is OBSOLETE but lacks a replacedBy attribute.\n",oldPdbId);
					return null;
				}
				// Some PDBs are not replaced.
				if(replacement.equals("NONE")) {
					return null;
				}
				
				// Return the replacement.
				if(recurse) {
					return PDBStatus.getReplacement(replacement, recurse);
				}
				else {
					return replacement;
				}
			}
			case UNKNOWN:
				return null;
			default: { //TODO handle other cases explicitly. They might have other syntax than "replacedBy"
				String replacement = attrs.get("replacedBy");
				if(replacement == null) {
					// If no "replacedBy" attribute, assume at the root.
					// TODO is this correct?
					return oldPdbId;
				}
				// Some PDBs are not replaced.
				if(replacement.equals("NONE")) {
					return null;
				}
				
				return replacement;
			}
		}
	}