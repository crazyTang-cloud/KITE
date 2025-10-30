    public void testExportAndUnexport() {
        MetadataServiceExporter exporter = new ConfigurableMetadataServiceExporter();
        List<URL> urls = exporter.export();

        assertEquals(1, urls.size());

        URL url = urls.get(0);

        assertEquals("test", url.getParameter(APPLICATION_KEY));
        assertEquals(MetadataService.class.getName(), url.getServiceInterface());
        assertEquals("test", url.getParameter(GROUP_KEY));
        assertEquals(MetadataService.VERSION, url.getParameter(VERSION_KEY));
        assertEquals("mockprotocol", url.getProtocol());

        exporter.unexport();
    }