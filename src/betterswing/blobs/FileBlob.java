package betterswing.blobs;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;



public class FileBlob extends ImmutableBlob {
    private final String name;
    
    
    
    //copy
    public FileBlob(final FileBlob blob) {
        this(blob!=null ? blob.getName() : null, blob);
    }
    
    //raw
    public FileBlob() {
        super();
        name = null;
    }
    
    public FileBlob(final String name, final ImmutableBlob blob) {
        super(blob);
        this.name = name;
    }
    
    public FileBlob(final String name, final byte[] data) {
        super(data);
        this.name = name;
    }
    
    //convinience
    public FileBlob(final Path path) throws IOException {
        super(path);
        this.name = path!=null ? path.getFileName().toString() : null;
    }
    
    public FileBlob(final File file) throws IOException {
        super(file);
        this.name = file!=null ? file.getName() : null;
    }
    
    public FileBlob(final URI uri) throws IOException {
        super(uri);
        if(uri != null) {
            name = Paths.get(uri.getPath()).getFileName().toString();
        } else {
            name = null;
        }
    }
    
    public FileBlob(final URL url) throws IOException {
        super(url);
        if(url != null) {
            name = Paths.get(url.getPath()).getFileName().toString();
        } else {
            name = null;
        }
    }
    
    public FileBlob(final String name, final InputStream is)
            throws IOException {
        super(is);
        this.name = name;
    }
    
    
    
    public String getName() {
        return name;
    }
    
    
    
    //nevertheless all null safe
    @Override
    public int hashCode() {
        return Objects.hash(
            super.hashCode(),
            name
        );
    }
    
    @Override
    public boolean equals(final Object obj) {
        return super.equals(obj)
                && Objects.equals(name, ((FileBlob)obj).name);
    }
    
    @Override
    public String toString() {
        return name;
    }
}
