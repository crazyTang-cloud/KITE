	public void testAddWriter() {
		OutputCollector<Key, Value> oc = new OutputCollector<Key,Value>();
		
		Assert.assertTrue("Copy-flag bitmask not correctly computed", oc.fwdCopyFlags == 0);
		oc.addWriter(null, true);  //   1 ->   1
		Assert.assertTrue("Copy-flag bitmask not correctly computed", oc.fwdCopyFlags == 1);
		oc.addWriter(null, false); //   2 ->   0
		Assert.assertTrue("Copy-flag bitmask not correctly computed", oc.fwdCopyFlags == 1);
		oc.addWriter(null, false); //   4 ->   0
		Assert.assertTrue("Copy-flag bitmask not correctly computed", oc.fwdCopyFlags == 1);
		oc.addWriter(null, true);  //   8 ->   8
		Assert.assertTrue("Copy-flag bitmask not correctly computed", oc.fwdCopyFlags == 9);
		oc.addWriter(null, true);  //  16 ->  16
		Assert.assertTrue("Copy-flag bitmask not correctly computed", oc.fwdCopyFlags == 25);
		oc.addWriter(null, false); //  32 ->   0
		Assert.assertTrue("Copy-flag bitmask not correctly computed", oc.fwdCopyFlags == 25);
		oc.addWriter(null, false); //  64 ->   0
		Assert.assertTrue("Copy-flag bitmask not correctly computed", oc.fwdCopyFlags == 25);
		oc.addWriter(null, true);  // 128 -> 128
		Assert.assertTrue("Copy-flag bitmask not correctly computed", oc.fwdCopyFlags == 153);
		oc.addWriter(null, true);  // 256 -> 256
		Assert.assertTrue("Copy-flag bitmask not correctly computed", oc.fwdCopyFlags == 409);
		oc.addWriter(null, true);  // 512 -> 512
		Assert.assertTrue("Copy-flag bitmask not correctly computed", oc.fwdCopyFlags == 921);
		
	}