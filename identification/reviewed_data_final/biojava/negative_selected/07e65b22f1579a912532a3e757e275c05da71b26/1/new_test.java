    	void testValidationFiles() throws IOException{
    		URL sourceUrl = new URL("https://files.wwpdb.org/pub/pdb/data/structures/divided/mmCIF/45/145d.cif.gz");
    		File destFile = new File(System.getProperty("java.io.tmpdir"), "145d.cif.gz");
    		File sizeFile = new File(destFile.getParentFile(), destFile.getName()+".size");
    		File hashFile = new File(destFile.getParentFile(), destFile.getName()+".hash_MD5");
    		System.out.println(destFile.getAbsolutePath());
    		destFile.delete();
    		sizeFile.delete();
    		hashFile.delete();
    		assertFalse(destFile.exists(), "couldn't delete dest file");
    		assertFalse(sizeFile.exists(), "couldn't delete size file");
    		assertFalse(hashFile.exists(), "couldn't delete hash file");
    		
    		FileDownloadUtils.downloadFile(sourceUrl, destFile);
    		assertTrue(destFile.exists(), "couldn't create dest file");

    		assertTrue(FileDownloadUtils.validateFile(destFile), "file detected to be invalid although there are no validation files");

    		PrintStream temp1 = new PrintStream(sizeFile);
    		temp1.print(15); // some wrong size value
    		temp1.close();
    		assertFalse(FileDownloadUtils.validateFile(destFile), "file not detected to be invalid although size value is wrong.");
    		System.out.println("Just ignore the previous warning. It is expected.");
    		
    		FileDownloadUtils.createValidationFiles(sourceUrl, destFile, null, FileDownloadUtils.Hash.UNKNOWN);
    		assertTrue(sizeFile.exists(), "couldn't create size file");
    		assertTrue(FileDownloadUtils.validateFile(destFile), "file not detected to be invalid although there is correct size validation file");

    		PrintStream temp2 = new PrintStream(hashFile);
    		temp2.print("ABCD"); // some wrong hash value
    		temp2.close();
    		//This is not yet implemented. I am using this test for documentation purpose.
    		assertThrows(UnsupportedOperationException.class, 
    				() -> FileDownloadUtils.validateFile(destFile), 
    				"file not detected to be invalid although hash value is wrong.");
    		
    		destFile.delete();
    		sizeFile.delete();
    		hashFile.delete();
    	}