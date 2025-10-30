    public void testSave() throws IOException, ConfigurationException
    {
        // save the Configuration as a String...
        StringWriter sw = new StringWriter();
        jsonConfiguration.write(sw);
        String output = sw.toString();

        // ..and then try parsing it back
        ObjectMapper mapper = new ObjectMapper();
        MapType type = mapper.getTypeFactory().constructMapType(Map.class,
                String.class, Object.class);
        Map<String, Object> parsed = mapper.readValue(output, type);
        assertEquals(7, parsed.entrySet().size());
        assertEquals("value1", parsed.get("key1"));

        Map key2 = (Map) parsed.get("key2");
        assertEquals("value23", key2.get("key3"));

        List<String> key5 =
                (List<String>) ((Map) parsed.get("key4")).get("key5");
        assertEquals(2, key5.size());
        assertEquals("col1", key5.get(0));
        assertEquals("col2", key5.get(1));

        List<?> capitals = (List<?>) parsed.get("capitals");
        Map<?, ?> capUk = (Map<?, ?>) capitals.get(1);
        assertEquals("London", capUk.get("capital"));
    }