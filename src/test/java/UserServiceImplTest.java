

import com.kuleshov.task4.dao.UserDao;
import com.kuleshov.task4.entity.User;
import com.kuleshov.task4.exception.DaoException;
import com.kuleshov.task4.exception.ServiceException;
import com.kuleshov.task4.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    public void setUp() throws Exception {
        userService = UserServiceImpl.getInstance();
        Field field = UserServiceImpl.class.getDeclaredField("userDao");
        field.setAccessible(true);
        field.set(userService, userDao);
    }

    @Test
    public void testLoginSuccess() throws DaoException, ServiceException {
        String login = "testUser";
        String password = "password123";
        String expectedHash = "ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f";

        User mockUser = new User(1L, login, expectedHash, "CLIENT", "test@example.com");
        Mockito.when(userDao.findByLogin(login)).thenReturn(Optional.of(mockUser));

        boolean result = userService.login(login, password);

        Assertions.assertTrue(result);
    }

    @Test
    public void testLoginUserNotFound() throws DaoException, ServiceException {
        String login = "unknownUser";
        Mockito.when(userDao.findByLogin(login)).thenReturn(Optional.empty());

        boolean result = userService.login(login, "password");

        Assertions.assertFalse(result);
    }

    @Test
    public void testRegisterSuccess() throws DaoException, ServiceException {
        String login = "newUsername";
        String email = "new@example.com";
        String password = "password123";

        Mockito.when(userDao.findByLogin(login)).thenReturn(Optional.empty());
        Mockito.when(userDao.save(Mockito.any(User.class))).thenReturn(true);

        boolean result = userService.register(login, email, password);

        Assertions.assertTrue(result);
    }

    @Test
    public void testRegisterUserAlreadyExists() throws DaoException, ServiceException {
        String login = "existingUser";
        User existingUser = new User(1L, login, "hash", "CLIENT", "existing@example.com");

        Mockito.when(userDao.findByLogin(login)).thenReturn(Optional.of(existingUser));

        boolean result = userService.register(login, "new@example.com", "password");

        Assertions.assertFalse(result);
    }

    @Test
    public void testLoginThrowsServiceExceptionOnDaoError() throws DaoException {
        String login = "errorUser";
        Mockito.when(userDao.findByLogin(login)).thenThrow(new DaoException("Database failure"));

        Assertions.assertThrows(ServiceException.class, () -> {
            userService.login(login, "password");
        });
    }
}
