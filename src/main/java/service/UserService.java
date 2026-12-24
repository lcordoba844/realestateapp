package service;

import dao.UserDao;
import model.User;
import model.UserRole;
import util.PasswordUtils;

import java.sql.SQLException;
import java.util.Locale;
import java.util.regex.Pattern;

public class UserService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final UserDao userDao = new UserDao();

    public User login(String email, String password) throws SQLException {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        User user = userDao.findByEmail(normalizeEmail(email));
        if (user != null && user.isActive() && PasswordUtils.verifyPassword(password, user.getPasswordHash())) {
            return user;
        }
        return null;
    }

    public boolean register(String email, String password, UserRole role) throws SQLException {
        String normalizedEmail = email == null ? "" : normalizeEmail(email);
        if (normalizedEmail.length() > 254 || !EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException("Ingresá un correo electrónico válido.");
        }
        if (password == null || password.isBlank() || password.length() < 8 || password.length() > 128) {
            throw new IllegalArgumentException("La contraseña debe tener entre 8 y 128 caracteres.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Seleccioná un rol válido.");
        }
        return userDao.insert(normalizedEmail, PasswordUtils.hashPassword(password), role);
    }

    private String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
