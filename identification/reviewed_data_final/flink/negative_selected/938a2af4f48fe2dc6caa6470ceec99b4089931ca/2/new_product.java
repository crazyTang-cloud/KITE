	public void setNull(long[] mask) {
		for (int maskPos = 0, i = 0; i < this.numFields;) {
			long currMask = mask[maskPos];
			for (int k = 64; i < this.numFields && k > 0; --k, i++, currMask >>>= 1) {
				if ((currMask & 0x1) != 0) {
					internallySetField(i, null);
				}
			}
		}
	}