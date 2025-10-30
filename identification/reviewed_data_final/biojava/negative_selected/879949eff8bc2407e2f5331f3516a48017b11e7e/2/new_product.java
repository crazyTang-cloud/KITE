	public static List<RCSBLigands> getFromPdbIds(String... pdbIds) {
		InputStream is;
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < pdbIds.length; i++) {
			if (i > 0) sb.append(",");
			sb.append(pdbIds[i]);
		}
		try {
			URL url = new URL(PDB_URL_STUB + sb.toString());
			is = url.openConnection().getInputStream();
		} catch (IOException e) {
			logger.log(Level.WARNING,"Couldn't open connection", e);
			return null;
		}
		return getFromPdbIds(is);
	}