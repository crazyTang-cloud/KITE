    public void testInstance() {

        MetadataReportService metadataReportService2 = MetadataReportService.instance(new Supplier<URL>() {
            @Override
            public URL get() {
                return url;
            }
        });
        Assert.assertSame(metadataReportService1, metadataReportService2);
        Assert.assertEquals(metadataReportService1.metadataReportUrl, url);
    }