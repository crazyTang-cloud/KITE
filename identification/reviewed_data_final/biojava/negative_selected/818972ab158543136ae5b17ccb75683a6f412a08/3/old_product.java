	public static Status[] getStatus(String[] pdbIds) {
		Status[] statuses = new Status[pdbIds.length];

		List<Map<String,String>> attrList = getStatusIdRecords(pdbIds);
		//Expect a single record
		if(attrList == null || attrList.size() != pdbIds.length) {
			System.err.println("Error getting Status for "+pdbIds+" from the PDB website.");
			return null;
		}


		for(int pdbNum = 0;pdbNum<pdbIds.length;pdbNum++) {
			//Locate first element of attrList with matching structureId.
			//attrList is usually short, so don't worry about performance
			boolean foundAttr = false;
			for( Map<String,String> attrs : attrList) {

				//Check that the record matches pdbId
				String id = attrs.get("structureId");
				if(id == null || !id.equalsIgnoreCase(pdbIds[pdbNum])) {
					continue;
				}

				//Check that the status is given
				String statusStr = attrs.get("status");
				if(statusStr == null ) {
					System.err.println("Error: No status returned for "+pdbIds[pdbNum]);
					statuses[pdbNum] = null;
				}

				Status status = Status.fromString(statusStr);
				if(status == null) {
					System.err.println("Error: Unknown status '"+statusStr+"'");
					statuses[pdbNum] = null;
				}

				statuses[pdbNum] = status;
				foundAttr = true;
			}
			if(!foundAttr) {
				System.err.println("Error: No result found for "+pdbIds[pdbNum]);
				statuses[pdbNum] = null;
			}
		}

		return statuses;
	}