package university.management.system.auth;

import org.mindrot.jbcrypt.BCrypt;

public class HashGenerator {
    public static void main(String[] args) {
        // This is the password for your sample admin user
        String plainTextPassword = "admin123";

        // Generate a hash. The "gensalt" part creates a random "salt"
        // and bakes it into the hash. This is a key part of bcrypt.
        String hashedPassword = BCrypt.hashpw(plainTextPassword, BCrypt.gensalt());

        System.out.println("Your password is: " + plainTextPassword);
        System.out.println("Store this HASH in the database: " + hashedPassword);
    }
}