package betterswing.collections;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;



public final class ListModifications {
    private ListModifications() { }
    
    
    public static void checkIndexRange(final List<?> list, final int index)
            throws NullPointerException, IndexOutOfBoundsException {
        Objects.requireNonNull(list);
        if(index<0 || list.size()<=index) {
            throw new IndexOutOfBoundsException();
        }
    }
    
    public static void checkIndicesRange(
            final List<?> list, final int[] indices)
            throws NullPointerException, IndexOutOfBoundsException {
        Objects.requireNonNull(list);
        Objects.requireNonNull(indices);
        for(final int index : indices) {
            if(index<0 || list.size()<=index) {
                throw new IndexOutOfBoundsException();
            }
        }
    }
    
    public static void sortAndCheckDuplicates(final int[] indices)
            throws NullPointerException, IllegalArgumentException {
        Objects.requireNonNull(indices);
        Arrays.sort(indices);
        for(int i=1; i<indices.length; ++i) {
            if(indices[i] == indices[i-1]) {
                throw new IllegalArgumentException(
                        "Duplicate index " + indices[i]
                );
            }
        }
    }
    
    
    public static void remove(final List<?> list, final int[] indices)
            throws NullPointerException, IndexOutOfBoundsException,
            IllegalArgumentException {
        //null checks
        checkIndicesRange(list, indices);
        sortAndCheckDuplicates(indices);
        
        for(int i=indices.length-1; i>=0; --i) {
            list.remove(indices[i]);
        }
    }
    
    public static void moveDown(final List<?> list, final int[] indices)
            throws NullPointerException, IndexOutOfBoundsException,
            IllegalArgumentException {
        //null checks
        checkIndicesRange(list, indices);
        sortAndCheckDuplicates(indices);
        
        for(int i=0; i<indices.length; ++i) {
            //first block doesn't get moved
            if(indices[i] != i) {
                final int index = indices[i];
                Collections.swap(list, index, index-1);
                indices[i] = index - 1;
            }
        }
    }
    
    public static void moveUp(final List<?> list, final int[] indices)
            throws NullPointerException, IndexOutOfBoundsException,
            IllegalArgumentException {
        //null checks
        checkIndicesRange(list, indices);
        sortAndCheckDuplicates(indices);
        
        for(int i=indices.length-1; i>=0; --i) {
            //last block doesn't get moved
            if(indices[i] != list.size()-indices.length+i) {
                final int index = indices[i];
                Collections.swap(list, index, index+1);
                indices[i] = index + 1;
            }
        }
    }
}
