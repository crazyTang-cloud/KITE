	public void testToUpperLowerCase() {
		assertEquals(fromString("我是中国人"),
			fromString("我是中国人").toLowerCase());
		assertEquals(fromString("我是中国人"),
			fromString("我是中国人").toUpperCase());

		assertEquals(fromString("abcdefg"),
			fromString("aBcDeFg").toLowerCase());
		assertEquals(fromString("ABCDEFG"),
			fromString("aBcDeFg").toUpperCase());

		assertEquals(fromString("!@#$%^*"),
			fromString("!@#$%^*").toLowerCase());
		assertEquals(fromString("!@#$%^*"),
			fromString("!@#$%^*").toLowerCase());
		// Test composite in BinaryRow.
		BinaryRow row = new BinaryRow(20);
		BinaryRowWriter writer = new BinaryRowWriter(row);
		writer.writeString(0, BinaryString.fromString("a"));
		writer.writeString(1, BinaryString.fromString("我是中国人"));
		writer.writeString(3, BinaryString.fromString("aBcDeFg"));
		writer.writeString(5, BinaryString.fromString("!@#$%^*"));
		writer.complete();

		assertEquals(fromString("A"), row.getString(0).toUpperCase());
		assertEquals(fromString("我是中国人"), row.getString(1).toUpperCase());
		assertEquals(fromString("我是中国人"), row.getString(1).toLowerCase());
		assertEquals(fromString("ABCDEFG"), row.getString(3).toUpperCase());
		assertEquals(fromString("abcdefg"), row.getString(3).toLowerCase());
		assertEquals(fromString("!@#$%^*"), row.getString(5).toUpperCase());
		assertEquals(fromString("!@#$%^*"), row.getString(5).toLowerCase());
	}