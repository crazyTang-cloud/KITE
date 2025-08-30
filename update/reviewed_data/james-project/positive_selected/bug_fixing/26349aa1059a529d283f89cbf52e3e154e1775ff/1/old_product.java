    public String[] getDomains() throws DomainListException {
        List<String> domains = getDomainListInternal();
        if (domains != null) {

            String hostName;
            try {
                hostName = getDNSServer().getHostName(getDNSServer().getLocalHost());
            } catch (UnknownHostException ue) {
                hostName = "localhost";
            }

            getLogger().info("Local host is: " + hostName);

            if (autoDetect && (!hostName.equals("localhost"))) {
                domains.add(hostName.toLowerCase(Locale.US));
            }

            if (autoDetectIP) {
                domains.addAll(getDomainsIP(domains, dns, getLogger()));
            }

            if (getLogger().isInfoEnabled()) {
                for (String domain : domains) {
                    getLogger().debug("Handling mail for: " + domain);
                }
            }
            if (domains.isEmpty()) {
                return null;
            } else {
                return domains.toArray(new String[domains.size()]);
            }
        } else {
            return null;
        }
    }