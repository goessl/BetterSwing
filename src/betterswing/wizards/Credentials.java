package betterswing.wizards;

import java.util.Objects;



public class Credentials {
    
    private final String username, password;
    
    
    
    public Credentials(final String username, final char[] password) {
        this(username, password!=null ? new String(password) : null);
    }
    
    public Credentials(final String username, final String password) {
        this.username = username;
        this.password = password;
    }
    
    
    
    public String getUsername() {
        return username;
    }
    
    public String getPassword() {
        return password;
    }
    
    
    
    @Override
    public int hashCode() {
        return Objects.hash(username, password);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if(this == obj) {
            return true;
        }
        if(obj==null || getClass()!=obj.getClass()) {
            return false;
        }
        final Credentials other = (Credentials)obj;
        return Objects.equals(this.username, other.username)
            && Objects.equals(this.password, other.password);
    }
}
