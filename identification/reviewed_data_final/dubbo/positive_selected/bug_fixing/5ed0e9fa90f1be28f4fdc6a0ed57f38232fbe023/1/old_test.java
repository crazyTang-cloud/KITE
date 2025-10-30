    protected void testEecode_assertEquals(Object request,byte[] ret, boolean isServerside) throws IOException{
        //init channel
        Channel channel = isServerside? getServerSideChannel(url) : getCliendSideChannel(url);
        
        UnsafeByteArrayOutputStream bos = new UnsafeByteArrayOutputStream(1024);
        
        codec.encode(channel, bos, request);
        bos.flush();
        bos.close();
        InputStream is = new ByteArrayInputStream(bos.toByteArray());
        byte[] data = new byte[is.available()];
        is.read(data);
        
        Assert.assertEquals(ret.length, data.length);
        for(int i=0;i<ret.length;i++){
            if (ret[i] != data[i]){
                Assert.fail();
            }
        }
    }