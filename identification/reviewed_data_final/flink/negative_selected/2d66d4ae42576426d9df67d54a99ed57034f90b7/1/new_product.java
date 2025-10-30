	public String toString() {
		if (javaObject == null) {
			byte[] bytes = SegmentsUtil.allocateReuseBytes(sizeInBytes);
			SegmentsUtil.copyToBytes(segments, offset, bytes, 0, sizeInBytes);
			javaObject = StringUtf8Utils.decodeUTF8(bytes, 0, sizeInBytes);
		}
		return javaObject;
	}