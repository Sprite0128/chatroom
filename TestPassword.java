import org.mindrot.jbcrypt.BCrypt;

public class TestPassword {
    public static void main(String[] args) {
        // Test password
        String password = "123456";
        
        // Generate hash
        String hash = BCrypt.hashpw(password, BCrypt.gensalt(10));
        System.out.println("Generated hash for '123456': " + hash);
        
        // Test existing hash from database
        String dbHash = "$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG";
        boolean matches = BCrypt.checkpw(password, dbHash);
        System.out.println("Password '123456' matches db hash: " + matches);
    }
}