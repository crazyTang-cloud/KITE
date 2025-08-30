        public byte[] decode(final byte[] bytes) {
            if (bytes == null) {
                return null;
            }
            final ByteArrayBuffer buffer = new ByteArrayBuffer(bytes.length);
            for (int i = 0; i < bytes.length; i++) {
                final int b = bytes[i];
                if (b == ESCAPE_CHAR) {
                    if (i >= bytes.length - 2) {
                        throw new IllegalArgumentException("Invalid encoding: too short");
                    }
                    final int u = digit16(bytes[++i]);
                    final int l = digit16(bytes[++i]);
                    buffer.append((char) ((u << 4) + l));
                } else {
                    buffer.append(b);
                }
            }
            return buffer.toByteArray();
        }