package betterswing.blobs;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;



public class ImmutableBlob implements Serializable {
    private final byte[] data;
    
    
    
    //copy
    public ImmutableBlob(final ImmutableBlob blob) {
        data = blob!=null ? blob.data : null;
    }
    
    //raw
    public ImmutableBlob() {
        data = null;
    }
    
    public ImmutableBlob(final byte[] data) {
        this.data = data!=null ? Arrays.copyOf(data, data.length) : null;
    }
    
    //convinience
    public ImmutableBlob(final Path path)
            throws IOException, OutOfMemoryError {
        data = path!=null ? Files.readAllBytes(path) : null;
    }
    
    public ImmutableBlob(final File file) throws IOException {
        this(file!=null ? new FileInputStream(file) : null);
    }
    
    public ImmutableBlob(final URI uri) throws IOException {
        this(uri!=null ? uri.toURL() : null);
    }
    
    public ImmutableBlob(final URL url) throws IOException {
        this(url!=null ? url.openStream() : null);
    }
    
    public ImmutableBlob(final InputStream is) throws IOException {
        if(is != null) {
            try(final InputStream input=is; final ByteArrayOutputStream baos
                    = new ByteArrayOutputStream()) {
                final byte[] buffer = new byte[8192];
                int bytesRead;
                while((bytesRead=input.read(buffer)) != -1) {
                    baos.write(buffer, 0, bytesRead);
                }
                data = baos.toByteArray();
            }
        } else {
            data = null;
        }
    }
    
    
    
    //nevertheless all null safe
    public int size() {
        return data!=null ? data.length : -1;
    }
    
    public byte[] getData() {
        return data!=null ? Arrays.copyOf(data, data.length) : null;
    }
    
    public ByteArrayInputStream getStream() {
        return data!=null ? new ByteArrayInputStream(data) : null;
    }
    
    
    
    @Override
    public int hashCode() {
        return Arrays.hashCode(data);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if(this == obj) {
            return true;
        }
        if(obj == null) {
            return false;
        }
        if(getClass() != obj.getClass()) {
            return false;
        }
        final ImmutableBlob other = (ImmutableBlob)obj;
        return Arrays.equals(this.data, other.data);
    }
}
