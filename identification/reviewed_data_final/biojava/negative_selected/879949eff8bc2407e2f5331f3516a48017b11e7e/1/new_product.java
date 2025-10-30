	public static RCSBLigands getFromPdbId(String pdbId) {
		InputStream is;
		try {
			URL url = new URL(PDB_URL_STUB + pdbId);
			is = url.openConnection().getInputStream();
		} catch (IOException e) {
			logger.log(Level.WARNING,"Couldn't open connection", e);
			return null;
		}
		return getFromPdbId(is);
	}