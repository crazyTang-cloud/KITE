	public boolean equals(Object obj) {
		if (!(obj instanceof ResidueNumber))
			return false;

		if (obj==this)
			return true;

		ResidueNumber anNumber = (ResidueNumber) obj;



		if (insCode!=null) {
			if (insCode != anNumber.getInsCode()) 
				return false;
		} else {
			if (anNumber.getInsCode()!=null)
				return false;
		}
		if (seqNum!=null) {
			if (!seqNum.equals(anNumber.getSeqNum()))
				return false;
		} else {
			if (anNumber.getSeqNum()!=null)
				return false;
		}

		if ( chainId != null) {
			if ( ! chainId.equals(anNumber.getChainId()))
				return false;
		} else {
			if ( anNumber.getChainId() != null)
				return false;
		}

		return true;
	}