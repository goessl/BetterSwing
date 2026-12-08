package betterswing.blobs;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Objects;

import org.apache.commons.io.FilenameUtils;


/**
 * An immutable blob with an additional nullable file name.
 * 
 * Data and file name are independently nullable.
 * File names from URLs and URIs are decoded.
 */
public class ImmutableFileBlob extends ImmutableBlob {
    
    private final String fileName;
    
    
    //constructors
    //empty
    /**
     * Constructs a new ImmutableFileBlob with null as file name and data.
     */
    public ImmutableFileBlob() {
        this((String)null, (byte[])null);
    }
    
    //raw
    /**
     * Constructs a new ImmutableFileBlob with a copy of the given data.
     * 
     * @param fileName nullable file name
     * @param data nullable data to copy
     */
    public ImmutableFileBlob(final String fileName, final byte[] data) {
        super(data);
        this.fileName = fileName;
    }
    
    /**
     * Constructs a new ImmutableFileBlob, sharing the underlying data.
     * 
     * @param fileName nullable file name
     * @param blob nullable blob to share the data with
     */
    public ImmutableFileBlob(final String fileName, final ImmutableBlob blob) {
        super(blob);
        this.fileName = fileName;
    }
    
    //copy
    /**
     * Constructs a new ImmutableFileBlob, sharing the underlying data.
     * 
     * @param other nullable blob to copy
     */
    public ImmutableFileBlob(final ImmutableFileBlob other) {
        this(other!=null ? other.fileName : null, other);
    }
    
    //convenience
    /**
     * Reads all remaining bytes; the stream is not closed.
     * 
     * @param fileName nullable file name
     * @param inputStream nullable stream
     * @throws IOException if reading fails
     */
    public ImmutableFileBlob(
            final String fileName, final InputStream inputStream)
            throws IOException {
        super(inputStream);
        this.fileName = fileName;
    }
    
    /**
     * Reads the whole file and takes its name.
     * 
     * @param file nullable file
     * @throws IOException if reading fails
     */
    public ImmutableFileBlob(final File file) throws IOException {
        super(file);
        fileName = file!=null ? file.getName() : null;
    }
    
    /**
     * Reads the whole file and takes its name.
     * 
     * <ul>
     * <li><pre>{@code
     * fileName = Objects.toString(path.getFileName(), null);
     * }</pre>
     * used, Java 8, native, null for root
     * <li><pre>{@code
     * fileName = PathUtils.getFileNameString(path);
     * }</pre>
     * Java 8, Apache Commons IO, same as above, also null for null path
     * </ul>
     * 
     * @param path nullable path
     * @throws IOException if reading fails
     */
    public ImmutableFileBlob(final Path path) throws IOException {
        super(path);
        fileName = path != null
                   ? Objects.toString(path.getFileName(), null)
                   : null;
    }
    
    /**
     * Reads the whole resource and takes the decoded last path segment
     * as name.
     * 
     * <ul>
     * <li><pre>{@code
     * String name;
     * try {
     *     name = getFileName(url.toURI());
     * } catch(final URISyntaxException ex) {
     *     name = FilenameUtils.getName(url.getPath());
     * }
     * fileName = name;
     * }</pre>
     * used, Java 8, Apache Commons IO, decoded, all schemes,
     * raw path if no valid URI (never encoded), see URI constructor
     * <li><pre>{@code
     * final URI uri = url.toURI();
     * fileName = new File(uri.isOpaque()
     *                     ? uri.getSchemeSpecificPart()
     *                     : uri.getPath()).getName();
     * }</pre>
     * Java 8, native, package switch, decoded, all schemes,
     * platform dependent separators, throws URISyntaxException
     * <li><pre>{@code
     * fileName = new File(url.toURI()).getName();
     * }</pre>
     * Java 8, native, package switch, decoded, file: only,
     * throws URISyntaxException
     * <li><pre>{@code
     * final File file = FileUtils.toFile(url);
     * fileName = file!=null ? file.getName() : null;
     * }</pre>
     * Java 8, Apache Commons IO, package switch, decoded, file: only
     * <li><pre>{@code
     * fileName = Objects.toString(Paths.get(url.toURI()).getFileName(), null);
     * }</pre>
     * Java 8, native, package switch, decoded, file: only,
     * throws URISyntaxException
     * <li><pre>{@code
     * final String path = url.toURI().getPath();
     * fileName = path!=null ? path.substring(path.lastIndexOf('/') + 1) : null;
     * }</pre>
     * Java 8, native, decoded, manual splitting, null for jar:,
     * throws URISyntaxException
     * <li><pre>{@code
     * fileName = url.getPath().substring(url.getPath().lastIndexOf('/') + 1);
     * }</pre>
     * Java 8, native, encoded, manual splitting, all schemes
     * <li><pre>{@code
     * fileName = FilenameUtils.getName(url.getPath());
     * }</pre>
     * Java 8, Apache Commons IO, same as above, also splits on '\'
     * <li><pre>{@code
     * fileName = Objects.toString(Paths.get(url.getPath()).getFileName(), null);
     * }</pre>
     * Java 8, native, package switch, broken: InvalidPathException
     * for file: and jar: URLs on Windows
     * <li><pre>{@code
     * fileName = URLDecoder.decode(
     *         url.getPath().substring(url.getPath().lastIndexOf('/') + 1),
     *         "UTF-8");
     * }</pre>
     * Java 8, native, broken: form decoding turns '+' into ' '
     * <li><pre>{@code
     * fileName = URLDecoder.decode(
     *         url.getPath().substring(url.getPath().lastIndexOf('/') + 1),
     *         StandardCharsets.UTF_8);
     * }</pre>
     * Java 10+, native, broken: form decoding turns '+' into ' '
     * </ul>
     * 
     * @param url nullable url
     * @throws IOException if reading fails
     * @throws IllegalArgumentException if the file name contains NUL
     */
    public ImmutableFileBlob(final URL url)
            throws IllegalArgumentException, IOException {
        super(url);
        String name;
        try {
            name = getFileName(url!=null ? url.toURI() : null);
        } catch(final URISyntaxException ex) { //no valid URI, so never encoded
            name = FilenameUtils.getName(url.getPath());
        }
        fileName = name;
    }
    
    /**
     * Reads the whole resource and takes the decoded last path segment
     * as name.
     * 
     * <ul>
     * <li><pre>{@code
     * fileName = FilenameUtils.getName(uri.isOpaque()
     *                                  ? uri.getSchemeSpecificPart()
     *                                  : uri.getPath());
     * }</pre>
     * used, Java 8, Apache Commons IO, decoded, all schemes
     * <li><pre>{@code
     * fileName = new File(uri.isOpaque()
     *                     ? uri.getSchemeSpecificPart()
     *                     : uri.getPath()).getName();
     * }</pre>
     * Java 8, native, package switch, decoded, all schemes,
     * platform dependent separators
     * <li><pre>{@code
     * this(uri.toURL());
     * }</pre>
     * Java 8, native, package switch, same as URL constructor,
     * converts back to URI
     * <li><pre>{@code
     * fileName = new File(uri).getName();
     * }</pre>
     * Java 8, native, package switch, decoded,
     * file: only, else IllegalArgumentException
     * <li><pre>{@code
     * fileName = Objects.toString(Paths.get(uri).getFileName(), null);
     * }</pre>
     * Java 8, native, package switch, decoded,
     * file: only, else FileSystemNotFoundException
     * <li><pre>{@code
     * final String path = uri.getPath();
     * fileName = path!=null ? path.substring(path.lastIndexOf('/') + 1) : null;
     * }</pre>
     * Java 8, native, decoded, manual splitting, null for jar:
     * <li><pre>{@code
     * fileName = FilenameUtils.getName(uri.getPath());
     * }</pre>
     * Java 8, Apache Commons IO, same as above, also splits on '\'
     * </ul>
     * 
     * @param uri nullable uri
     * @throws IOException if reading fails
     * @throws IllegalArgumentException if the URI is not absolute
     *         or the file name contains NUL
     */
    public ImmutableFileBlob(final URI uri)
            throws IllegalArgumentException, IOException {
        super(uri);
        fileName = getFileName(uri);
    }
    
    private static String getFileName(final URI uri) { //URI decodes, jar: URIs are opaque
        if(uri != null) {
            return FilenameUtils.getName(uri.isOpaque()
                                         ? uri.getSchemeSpecificPart()
                                         : uri.getPath());
        } else {
            return null;
        }
    }
    
    
    //accessors
    /**
     * Returns the file name.
     * 
     * @return file name, nullable
     */
    public String getFileName() {
        return fileName;
    }
    
    /**
     * Returns whether the file name is non-null.
     * 
     * @return whether the file name is non-null
     */
    public boolean hasFileName() {
        return fileName != null;
    }
    
    
    //object
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), fileName);
    }
    
    @Override
    public boolean equals(final Object obj) {
        return super.equals(obj)
                && Objects.equals(fileName, ((ImmutableFileBlob)obj).fileName);
    }
    
    @Override
    public String toString() {
        return Objects.toString(fileName);
    }
}
