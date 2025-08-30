	public void testLocalDistributedExecutorWithWordCount() {
		try {
			// set up the files
			File inFile = File.createTempFile("wctext", ".in");
			File outFile = File.createTempFile("wctext", ".out");
			inFile.deleteOnExit();
			outFile.deleteOnExit();
			
			FileWriter fw = new FileWriter(inFile);
			fw.write(WordCountITCase.TEXT);
			fw.close();
			
			// run WordCount
			WordCount wc = new WordCount();
			LocalDistributedExecutor lde = new LocalDistributedExecutor();
			lde.startNephele(2);
			lde.run( wc.createJob("4", "file://" + inFile.getAbsolutePath(), "file://" + outFile.getAbsolutePath()));
			
		} catch (Exception e) {
			e.printStackTrace();
			Assert.fail(e.getMessage());
		}
	}