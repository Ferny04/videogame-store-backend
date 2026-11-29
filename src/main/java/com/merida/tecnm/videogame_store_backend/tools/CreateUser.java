package com.merida.tecnm.videogame_store_backend.tools;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.Console;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;

public class CreateUser {

    public static void main(String[] args) {
        Console console = System.console();
        if (console == null) {
            System.err.println("Run CreateUser from an interactive terminal.");
            System.exit(1);
            return;
        }

        try {
            createUser(console);
        } catch (IllegalArgumentException exception) {
            System.err.println(exception.getMessage());
            System.exit(1);
        } catch (SQLException exception) {
            String message = "23505".equals(exception.getSQLState())
                    ? "This account already exists. No password was changed."
                    : "PostgreSQL refused the connection or insert. Check the server, database role and permissions.";
            System.err.println(message);
            System.exit(1);
        }
    }

    private static void createUser(Console console) throws SQLException {
        String port = console.readLine("Local PostgreSQL port [5432]: ");
        if (port == null || (!port.isBlank() && !port.matches("[0-9]{1,5}"))) {
            throw new IllegalArgumentException("Enter a valid local PostgreSQL port.");
        }
        int databasePort = port.isBlank() ? 5432 : Integer.parseInt(port);
        if (databasePort < 1 || databasePort > 65535) {
            throw new IllegalArgumentException("Enter a valid local PostgreSQL port.");
        }

        String databaseRole = console.readLine("PostgreSQL role: ");
        String username = console.readLine("New API username: ");
        if (databaseRole == null || databaseRole.isBlank() || username == null || username.isBlank()
                || username.codePointCount(0, username.length()) > 100 || username.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Enter a database role and an API username of up to 100 characters.");
        }

        String hash = readPasswordHash(console);
        char[] databasePassword = console.readPassword("PostgreSQL password: ");
        if (databasePassword == null) {
            throw new IllegalArgumentException("PostgreSQL password input canceled.");
        }

        try (var connection = DriverManager.getConnection("jdbc:postgresql://127.0.0.1:" + databasePort
                + "/videogame_store", databaseRole, new String(databasePassword));
             var statement = connection.prepareStatement("""
                     INSERT INTO public.usuarios (username, password_hash) VALUES (?, ?)
                     """)) {
            statement.setString(1, username);
            statement.setString(2, hash);
            statement.executeUpdate();
            console.printf("API account created.%n");
        } finally {
            Arrays.fill(databasePassword, '\0');
        }
    }

    private static String readPasswordHash(Console console) {
        char[] password = console.readPassword("New API password: ");
        char[] confirmation = console.readPassword("Repeat API password: ");
        try {
            if (password == null || !Arrays.equals(password, confirmation)) {
                throw new IllegalArgumentException("The passwords must match.");
            }
            CharBuffer candidate = CharBuffer.wrap(password);
            if (candidate.chars().allMatch(Character::isWhitespace)
                    || StandardCharsets.UTF_8.encode(candidate.duplicate()).remaining() > 72) {
                throw new IllegalArgumentException("Use a nonblank password of up to 72 UTF-8 bytes.");
            }
            return new BCryptPasswordEncoder().encode(candidate);
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
            if (confirmation != null) {
                Arrays.fill(confirmation, '\0');
            }
        }
    }
}
