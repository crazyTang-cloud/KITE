	public void testConfigure() 
	{
		try {
			Configuration config = new Configuration();
			config.setString(RecordInputFormat.FILE_PARAMETER_KEY, "file:///some/file/that/will/not/be/read");
			
			// check missing number of fields
			boolean validConfig = true;
			try {
				format.configure(config);
			} catch(IllegalArgumentException iae) {
				validConfig = false;
			}
			assertFalse(validConfig);
			
			// check missing file parser
			config.setInteger(RecordInputFormat.NUM_FIELDS_PARAMETER, 2);
			validConfig = true;
			try {
				format.configure(config);
			} catch(IllegalArgumentException iae) {
				validConfig = false;
			}
			assertFalse(validConfig);
			
			// check valid config
			config.setClass(RecordInputFormat.FIELD_PARSER_PARAMETER_PREFIX + 0, DecimalTextIntParser.class);
			config.setClass(RecordInputFormat.FIELD_PARSER_PARAMETER_PREFIX + 1, DecimalTextIntParser.class);
			validConfig = true;
			try {
				format.configure(config);
			} catch(IllegalArgumentException iae) {
				validConfig = false;
			}
			assertTrue(validConfig);
			
			// check invalid file parser config
			config.setInteger(RecordInputFormat.NUM_FIELDS_PARAMETER, 3);
			validConfig = true;
			try {
				format.configure(config);
			} catch(IllegalArgumentException iae) {
				validConfig = false;
			}
			assertFalse(validConfig);
			
			// check invalid field delimiter
			config.setClass(RecordInputFormat.FIELD_PARSER_PARAMETER_PREFIX + 2, DecimalTextIntParser.class);
			config.setString(RecordInputFormat.FIELD_DELIMITER_PARAMETER, "||");
			validConfig = true;
			try {
				format.configure(config);
			} catch(IllegalArgumentException iae) {
				validConfig = false;
			}
			assertFalse(validConfig);
			
			// check valid config
			config.setString(RecordInputFormat.FIELD_DELIMITER_PARAMETER, "|");
			validConfig = true;
			try {
				format.configure(config);
			} catch(IllegalArgumentException iae) {
				validConfig = false;
			}
			assertTrue(validConfig);
			
			// check invalid text pos config
			config.setInteger(RecordInputFormat.TEXT_POSITION_PARAMETER_PREFIX + 1, 0);
			validConfig = true;
			try {
				format.configure(config);
			} catch(IllegalArgumentException iae) {
				validConfig = false;
			}
			assertFalse(validConfig);
			
			// check valid text pos config
			config.setInteger(RecordInputFormat.TEXT_POSITION_PARAMETER_PREFIX + 0, 3);
			config.setInteger(RecordInputFormat.TEXT_POSITION_PARAMETER_PREFIX + 2, 9);
			validConfig = true;
			try {
				format.configure(config);
			} catch(IllegalArgumentException iae) {
				validConfig = false;
			}
			assertTrue(validConfig);
			
			// check invalid record pos config
			config.setInteger(RecordInputFormat.RECORD_POSITION_PARAMETER_PREFIX + 1, 0);
			validConfig = true;
			try {
				format.configure(config);
			} catch(IllegalArgumentException iae) {
				validConfig = false;
			}
			assertFalse(validConfig);
			
			// check valid record pos config
			config.setInteger(RecordInputFormat.RECORD_POSITION_PARAMETER_PREFIX + 0, 3);
			config.setInteger(RecordInputFormat.RECORD_POSITION_PARAMETER_PREFIX + 2, 9);
			validConfig = true;
			try {
				format.configure(config);
			} catch(IllegalArgumentException iae) {
				validConfig = false;
			}
			assertTrue(validConfig);
			
			// check forwarding of configuration
			config = new Configuration();
			config.setString(RecordInputFormat.FILE_PARAMETER_KEY, "file:///some/file/that/will/not/be/read");
			config.setString(RecordInputFormat.FIELD_DELIMITER_PARAMETER, "|");
			config.setInteger(RecordInputFormat.NUM_FIELDS_PARAMETER, 2);
			config.setClass(RecordInputFormat.FIELD_PARSER_PARAMETER_PREFIX + 0, ConfigForwardCheckParser.class);
			config.setInteger(RecordInputFormat.TEXT_POSITION_PARAMETER_PREFIX + 0, 0);
			config.setInteger(RecordInputFormat.RECORD_POSITION_PARAMETER_PREFIX + 0, 0);
			config.setClass(RecordInputFormat.FIELD_PARSER_PARAMETER_PREFIX + 1, ConfigForwardCheckParser.class);
			config.setInteger(RecordInputFormat.TEXT_POSITION_PARAMETER_PREFIX + 1, 1);
			config.setInteger(RecordInputFormat.RECORD_POSITION_PARAMETER_PREFIX + 1, 1);
			// config test values
			config.setString("MY-PARSER-TEST-KEY-1","MY-PARSER-TEST-VALUE");
			config.setInteger("MY-PARSER-TEST-KEY-2",42);
			
			new RecordInputFormat().configure(config);
			
		}
		catch (Exception ex) {
			Assert.fail("Test failed due to a " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
		}
	}