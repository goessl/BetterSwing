package betterswing.blobs;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.OptionalInt;

import org.apache.commons.io.IOUtils;


/**
 * An immutable container for a nullable byte array.
 * 
 * Hash calculated lazily and cached.
 */
public class ImmutableBlob {
    
    private final byte[] data;
    private OptionalInt cachedHashCode = OptionalInt.empty();
    
    
    //constructors
    //empty
    /**
     * Constructs a new ImmutableBlob with null as data.
     */
    public ImmutableBlob() {
        this((byte[])null);
    }
    
    //raw
    /**
     * Constructs a new ImmutableBlob with a copy of the given data.
     * 
     * <ul>
     * <li><pre>{@code
     * this.data = Arrays.copyOf(data, data.length);
     * }</pre>
     * used, Java 8, native
     * <li><pre>{@code
     * this.data = data.clone();
     * }</pre>
     * Java 8, native
     * <li><pre>{@code
     * this.data = new byte[data.length];
     * System.arraycopy(data, 0, this.data, 0, data.length);
     * }</pre>
     * Java 8, native
     * </ul>
     * 
     * @param data nullable data to copy
     */
    public ImmutableBlob(final byte[] data) {
        this.data = data!=null ? Arrays.copyOf(data, data.length) : null;
    }
    
    //copy
    /**
     * Constructs a new ImmutableBlob, sharing the underlying data.
     * 
     * @param other blob to copy
     */
    public ImmutableBlob(final ImmutableBlob other) {
        data = other!=null ? other.data : null;
    }
    
    //convenience 
    /**
     * Reads all remaining bytes; the stream is not closed.
     * 
     * <ul>
     * <li><pre>{@code
     * data = readAllBytes(inputStream);
     * }</pre>
     * used, Java 8, native
     * <li><pre>{@code
     * data = inputStream.readAllBytes();
     * }</pre>
     * Java 9+, native
     * </ul>
     * 
     * @param inputStream nullable stream
     * @throws IOException if reading fails
     */
    public ImmutableBlob(final InputStream inputStream) throws IOException {
        data = readAllBytes(inputStream);
    }
    
    /**
     * Reads the whole file.
     * 
     * <ul>
     * <li><pre>{@code
     * data = readAllBytesAndClose(new FileInputStream(file));
     * }</pre>
     * used, Java 8, native
     * <li><pre>{@code
     * data = Files.readAllBytes(file.toPath());
     * }</pre>
     * Java 8, native, package switch
     * <li><pre>{@code
     * data = FileUtils.readFileToByteArray(file);
     * }</pre>
     * Java 8, Apache Commons IO, same as above
     * <li><pre>{@code
     * try(final InputStream inputStream = new FileInputStream(file)) {
     *     data = inputStream.readAllBytes();
     * }
     * }</pre>
     * Java 9+, native
     * </ul>
     * 
     * @param file nullable file
     * @throws IOException if reading fails
     */
    public ImmutableBlob(final File file) throws IOException {
        data = file!=null
               ? readAllBytesAndClose(new FileInputStream(file))
               : null;
    }
    
    /**
     * Reads the whole file.
     * 
     * <ul>
     * <li><pre>{@code
     * data = Files.readAllBytes(path);
     * }</pre>
     * used, Java 8, native
     * </ul>
     * 
     * @param path nullable path
     * @throws IOException if reading fails
     */
    public ImmutableBlob(final Path path) throws IOException {
        data = path!=null ? Files.readAllBytes(path) : null;
    }
    
    /**
     * Reads the whole resource.
     * 
     * <ul>
     * <li><pre>{@code
     * data = readAllBytesAndClose(url.openStream());
     * }</pre>
     * used, Java 8, native
     * <li><pre>{@code
     * data = IOUtils.toByteArray(url);
     * }</pre>
     * Java 8, Apache Commons IO, same as above
     * <li><pre>{@code
     * try(final InputStream inputStream = url.openStream()) {
     *     data = inputStream.readAllBytes();
     * }
     * }</pre>
     * Java 9+, native
     * </ul>
     * 
     * @param url nullable url
     * @throws IOException if reading fails
     */
    public ImmutableBlob(final URL url) throws IOException {
        data = url!=null ? readAllBytesAndClose(url.openStream()) : null;
    }
    
    /**
     * Reads the whole resource.
     * 
     * <ul>
     * <li><pre>{@code
     * this(uri.toURL());
     * }</pre>
     * used, Java 8, native, package switch
     * <li><pre>{@code
     * data = IOUtils.toByteArray(uri);
     * }</pre>
     * Java 8, Apache Commons IO, same as above
     * </ul>
     * 
     * @param uri nullable uri
     * @throws IOException if reading fails
     * @throws IllegalArgumentException if the URI is not absolute
     */
    public ImmutableBlob(final URI uri)
            throws IllegalArgumentException, IOException {
        this(uri!=null ? uri.toURL() : null);
    }
    
    /**
     * Reads all remaining bytes; the stream is not closed.
     * 
     * <ul>
     * <li><pre>{@code
     * return IOUtils.toByteArray(inputStream);
     * }</pre>
     * used, Java 8, Apache Commons IO
     * <li><pre>{@code
     * final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
     * final byte[] buffer = new byte[8192];
     * for(int n; (n = inputStream.read(buffer)) != -1;) {
     *     outputStream.write(buffer, 0, n);
     * }
     * return outputStream.toByteArray();
     * }</pre>
     * Java 8, native
     * <li><pre>{@code
     * return inputStream.readAllBytes();
     * }</pre>
     * Java 9+, native
     * </ul>
     * 
     * @param inputStream nullable stream
     * @return all bytes, null for null stream
     * @throws IOException if reading fails
     */
    public static byte[] readAllBytes(final InputStream inputStream)
            throws IOException {
        return inputStream!=null ? IOUtils.toByteArray(inputStream) : null;
    }
    
    /**
     * Reads all remaining bytes and closes the stream.
     * 
     * <ul>
     * <li><pre>{@code
     * try(final InputStream in = inputStream) {
     *     return readAllBytes(in);
     * }
     * }</pre>
     * used, Java 8, native
     * </ul>
     * 
     * @param inputStream nullable stream
     * @return all bytes, null for null stream
     * @throws IOException if reading or closing fails
     */
    public static byte[] readAllBytesAndClose(final InputStream inputStream)
            throws IOException {
        try(final InputStream in = inputStream) {
            return readAllBytes(in);
        }
    }
    
    
    //accessors
    /**
     * Returns a copy of the data.
     * 
     * @return copy of the data, nullable
     */
    public byte[] getData() {
        return data!=null ? Arrays.copyOf(data, data.length) : null;
    }
    
    /**
     * Returns the length of the data.
     * 
     * @return length of the data, -1 if null
     */
    public int getLength() {
        return data!=null ? data.length : -1;
    }
    
    /**
     * Returns the indexed byte.
     * 
     * @param index element index
     * @return indexed byte
     * @throws NullPointerException if the data is null
     * @throws ArrayIndexOutOfBoundsException if the index is out of bounds
     */
    public byte getByte(final int index)
            throws NullPointerException, ArrayIndexOutOfBoundsException {
        return data[index];
    }
    
    /**
     * Returns a read only ByteBuffer wrapper.
     * 
     * @return read only ByteBuffer wrapping the data, nullable
     */
    public ByteBuffer getReadOnlyBuffer() {
        return data!=null ? ByteBuffer.wrap(data).asReadOnlyBuffer() : null;
    }
    
    /**
     * Returns a stream of the data.
     * 
     * @return stream of the data, nullable
     */
    public InputStream getStream() {
        return data!=null ? new ByteArrayInputStream(data) : null;
    }
    
    /**
     * Returns whether the data is null.
     * 
     * @return whether the data is null
     */
    public boolean isNull() {
        return data == null;
    }
    
    /**
     * Returns whether the data is non-null and has zero length.
     * 
     * @return whether the data is non-null and has zero length
     */
    public boolean isEmpty() {
        return data!=null && data.length == 0;
    }
    
    /**
     * Returns whether the data is non-null and non-empty.
     * 
     * @return whether the data is non-null and non-empty
     */
    public boolean hasData() {
        return data!=null && data.length > 0;
    }
    
    
    //object
    @Override
    public int hashCode() {
        if(!cachedHashCode.isPresent()) {
            cachedHashCode = OptionalInt.of(Arrays.hashCode(data));
        }
        return cachedHashCode.getAsInt();
    }
    
    @Override
    public boolean equals(final Object obj) {
        if(this == obj) {
            return true;
        }
        if(obj==null || getClass()!=obj.getClass()) {
            return false;
        }
        final ImmutableBlob other = (ImmutableBlob)obj;
        return Arrays.equals(this.data, other.data);
    }
    
    @Override
    public String toString() {
        return super.toString() + "[data.length=" + getLength() + ']';
    }
}
