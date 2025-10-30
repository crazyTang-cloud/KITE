	public BigDecimal getValue(int index) {
		return data.getTick(Math.max(0, index - 1)).getClosePrice();
	}