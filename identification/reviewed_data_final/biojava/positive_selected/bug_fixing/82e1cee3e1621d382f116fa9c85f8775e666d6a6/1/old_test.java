	public void testPathUrlTemplateExpansion() {
		DownloadChemCompProvider.setChemCompPathUrlTemplate("/my/path/{ccd_id:1-2}/dir/{ccd_id}.cif");
		String e1 = "/my/path/T/dir/ATP.cif";
		String r1 = DownloadChemCompProvider.expandPathUrlTemplate("ATP");
		//String r2 = DownloadChemCompProvider.expandPathUrlTemplate("A");
		//String r3 = DownloadChemCompProvider.expandPathUrlTemplate("AP");

		assertEquals(e1, r1);
	}