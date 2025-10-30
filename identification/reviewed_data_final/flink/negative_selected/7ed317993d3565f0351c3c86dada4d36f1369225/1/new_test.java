	public void singleRecordSetGetTest() {
		StreamRecord record = new StreamRecord(
				new Tuple9<String, Integer, Long, Boolean, Double, Byte, Character, Float, Short>(
						"Stratosphere", 1, 2L, true, 3.5, (byte) 0xa, 'a',
						0.1f, (short) 42));

		assertEquals(9, record.getNumOfFields());
		assertEquals(1, record.getNumOfTuples());

		assertEquals("Stratosphere", record.getString(0));
		assertEquals((Integer) 1, record.getInteger(1));
		assertEquals((Long) 2L, record.getLong(2));
		assertEquals(true, record.getBoolean(3));
		assertEquals((Double) 3.5, record.getDouble(4));
		assertEquals((Byte) (byte) 0xa, record.getByte(5));
		assertEquals((Character) 'a', record.getCharacter(6));
		assertEquals((Float) 0.1f, record.getFloat(7));
		assertEquals((Short) (short) 42, record.getShort(8));

		Tuple9<String, Integer, Long, Boolean, Double, Byte, Character, Float, Short> tuple = 
				new Tuple9<String, Integer, Long, Boolean, Double, Byte, Character, Float, Short>();

		record.getTupleInto(tuple);

		assertEquals("Stratosphere", tuple.getField(0));
		assertEquals((Integer) 1, tuple.getField(1));
		assertEquals((Long) 2L, tuple.getField(2));
		assertEquals(true, tuple.getField(3));
		assertEquals((Double) 3.5, tuple.getField(4));
		assertEquals((Byte) (byte) 0xa, tuple.getField(5));
		assertEquals((Character) 'a', tuple.getField(6));
		assertEquals((Float) 0.1f, tuple.getField(7));
		assertEquals((Short) (short) 42, tuple.getField(8));

		record.setString(0, "Streaming");
		record.setInteger(1, 2);
		record.setLong(2, 3L);
		record.setBoolean(3, false);
		record.setDouble(4, 4.5);
		record.setByte(5, (byte) 0xb);
		record.setCharacter(6, 'b');
		record.setFloat(7, 0.2f);
		record.setShort(8, (short) 69);

		assertEquals("Streaming", record.getString(0));
		assertEquals((Integer) 2, record.getInteger(1));
		assertEquals((Long) 3L, record.getLong(2));
		assertEquals(false, record.getBoolean(3));
		assertEquals((Double) 4.5, record.getDouble(4));
		assertEquals((Byte) (byte) 0xb, record.getByte(5));
		assertEquals((Character) 'b', record.getCharacter(6));
		assertEquals((Float) 0.2f, record.getFloat(7));
		assertEquals((Short) (short) 69, record.getShort(8));

		record.setString(0, 0, "");
		record.setInteger(0, 1, 0);
		record.setLong(0, 2, 0L);
		record.setBoolean(0, 3, false);
		record.setDouble(0, 4, 0.);
		record.setByte(0, 5, (byte) 0x0);
		record.setCharacter(0, 6, '\0');
		record.setFloat(0, 7, 0.f);
		record.setShort(0, 8, (short) 0);

		assertEquals("", record.getString(0, 0));
		assertEquals((Integer) 0, record.getInteger(0, 1));
		assertEquals((Long) 0L, record.getLong(0, 2));
		assertEquals(false, record.getBoolean(0, 3));
		assertEquals((Double) 0., record.getDouble(0, 4));
		assertEquals((Byte) (byte) 0x0, record.getByte(0, 5));
		assertEquals((Character) '\0', record.getCharacter(0, 6));
		assertEquals((Float) 0.f, record.getFloat(0, 7));
		assertEquals((Short) (short) 0, record.getShort(0, 8));
				

	}