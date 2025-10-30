	public static String getCurrent(String oldPdbId) throws IOException {
		URL url = new URL(String.format(STATUS_ENDPOINT, DEFAULT_RCSB_DATA_API_SERVER, oldPdbId.toUpperCase()));
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode node = objectMapper.readValue(url.openStream(), JsonNode.class);
		JsonNode rcsbRepoHoldingsNode = node.get("rcsb_repository_holdings_combined");
		Status st = Status.fromString(rcsbRepoHoldingsNode.get("status").asText());
		if (st == Status.REMOVED) {
			JsonNode replacedByNode = rcsbRepoHoldingsNode.get("id_code_replaced_by_latest");
			if (replacedByNode != null)
				return replacedByNode.asText();
			else
				return null;
		} else if (st == Status.CURRENT) {
			return oldPdbId;
		} else {
			return null;
		}

	}