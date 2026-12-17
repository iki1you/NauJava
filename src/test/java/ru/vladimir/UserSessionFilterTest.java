package ru.vladimir;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import ru.vladimir.config.UserSessionFilter;
import ru.vladimir.model.AppUserDetails;
import ru.vladimir.model.User;
import ru.vladimir.repository.UserRepository;
import ru.vladimir.service.CurrentUserService;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

class UserSessionFilterTest {
    @AfterEach
    void clearLogin() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void renamedLoginCannotBindOldSessionToAnotherUser() throws Exception {
        User user = user();
        login(user);
        user.setLogin("new-login");
        UserRepository repository = mock(UserRepository.class);
        when(repository.findById(10L)).thenReturn(Optional.of(user));
        assertEquals(10L, new CurrentUserService(repository).getCurrentUser().getId());
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = (MockHttpSession) request.getSession();

        new UserSessionFilter(repository).doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertTrue(session.isInvalid());
        verify(repository, org.mockito.Mockito.atLeastOnce()).findById(10L);
    }

    @Test
    void changedPasswordEndsSession() throws Exception {
        User user = user();
        login(user);
        user.setPasswordHash("new-hash");
        UserRepository repository = mock(UserRepository.class);
        when(repository.findById(10L)).thenReturn(Optional.of(user));
        new UserSessionFilter(repository).doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void unchangedUserKeepsSessionAfterSpringErasesCredentials() throws Exception {
        User user = user();
        AppUserDetails details = login(user);
        details.eraseCredentials();
        UserRepository repository = mock(UserRepository.class);
        when(repository.findById(10L)).thenReturn(Optional.of(user));
        new UserSessionFilter(repository).doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain());
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
    }

    private User user() {
        User user = new User();
        user.setId(10L);
        user.setLogin("old-login");
        user.setPasswordHash("old-hash");
        return user;
    }

    private AppUserDetails login(User user) {
        AppUserDetails details = new AppUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities()));
        return details;
    }
}
