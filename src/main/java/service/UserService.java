package service;

import dao.UserDao;
import model.User;
import util.PasswordUtils;

import java.sql.SQLException;
import java.util.Locale;

public class UserService {
    private final UserDao userDao = new UserDao();

    public User login(String email, String password) throws SQLException {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        User user = userDao.findByEmail(email.strip().toLowerCase(Locale.ROOT));
        if (user != null && user.isActive() && PasswordUtils.verifyPassword(password, user.getPasswordHash())) {
            return user;
        }
        return null;
    }
}
