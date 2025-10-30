	public static Status[] getStatus(String[] pdbIds) throws IOException {

		URL url = new URL(String.format(STATUS_LIST_ENDPOINT, DEFAULT_RCSB_DATA_API_SERVER, String.join(",", pdbIds)));

		List<Status> statuses = new ArrayList<>();

		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode node = objectMapper.readValue(url.openStream(), JsonNode.class);

		if (node !=null && node.isArray()) {
			for (JsonNode record : node) {
				Status status = parseStatusRecord(record);
				statuses.add(status);
			}
		}

		if (statuses.size() != pdbIds.length) {
			logger.warn("RCSB status request was for {} ids, but {} were returned", pdbIds.length, statuses.size());
		}

		return statuses.toArray(new Status[0]);
	}