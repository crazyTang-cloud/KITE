	public Double getValue(int index) {
		HighestValueIndicator<BigDecimal> highestHigh = new HighestValueIndicator<BigDecimal>(maxPriceIndicator, timeFrame);
		LowestValueIndicator<BigDecimal> lowestMin = new LowestValueIndicator<BigDecimal>(minPriceIndicator, timeFrame);

		double highestHighPrice = highestHigh.getValue(index).doubleValue();
		double lowestLowPrice = lowestMin.getValue(index).doubleValue();

		return ((highestHighPrice - indicator.getValue(index).doubleValue()) / (highestHighPrice - lowestLowPrice))
				* -100d;
	}