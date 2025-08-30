	public void testPathUrlTemplateExpansion() {
		String templateStr = "/my/path/{ccd_id:1_2}/hello/{ccd_id:-1}/dir/abcdef/{ccd_id:2}/12345/{ccd_id}.cif";

		String e1 = "/my/path/T/hello/P/dir/abcdef/AT/12345/ATP.cif";
		String r1 = DownloadChemCompProvider.expandPathUrlTemplate(templateStr,"ATP");
		assertEquals(e1, r1);

		String e2 = "/my/path/D/hello/D/dir/abcdef/D/12345/D.cif";
		String r2 = DownloadChemCompProvider.expandPathUrlTemplate(templateStr,"D");
		assertEquals(e2, r2);
	}