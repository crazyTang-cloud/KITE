    static void writeFullyAt(FileChannel channel, ByteBuffer buf, long position) throws IOException {
        for (long currentPosition = position; buf.hasRemaining(); ) {
            int remaining = buf.remaining();
            int written = channel.write(buf, currentPosition);
            if (written <= 0) {
                throw new IOException("Failed to fully write: channel=" + channel + " length=" + remaining + " written=" + written);
            }
            currentPosition += written;
        }
    }