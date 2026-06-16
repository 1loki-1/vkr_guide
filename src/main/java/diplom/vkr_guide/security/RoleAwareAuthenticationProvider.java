package diplom.vkr_guide.security;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import diplom.vkr_guide.model.UserRole;
import diplom.vkr_guide.repository.AdminRepository;
import diplom.vkr_guide.repository.StudentRepository;
import diplom.vkr_guide.repository.TeacherRepository;

@Component
public class RoleAwareAuthenticationProvider implements AuthenticationProvider {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public RoleAwareAuthenticationProvider(StudentRepository studentRepository,
                                           TeacherRepository teacherRepository,
                                           AdminRepository adminRepository,
                                           PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String login = authentication.getName();
        String password = authentication.getCredentials().toString();

        return studentRepository.findByLogin(login)
                .filter(s -> passwordMatches(password, s.getPassword()))
                .map(s -> new AppUserDetails(
                        s.getId(),
                        s.getLogin(),
                        s.getPassword(),
                        UserRole.STUDENT,
                        s.getFullName()
                ))
                .map(this::createToken)

                .or(() -> teacherRepository.findByLogin(login)
                        .filter(t -> passwordMatches(password, t.getPassword()))
                        .map(t -> new AppUserDetails(
                                t.getId(),
                                t.getLogin(),
                                t.getPassword(),
                                UserRole.TEACHER,
                                t.getFullName()
                        ))
                        .map(this::createToken)
                )

                .or(() -> adminRepository.findByLogin(login)
                        .filter(a -> passwordMatches(password, a.getPassword()))
                        .map(a -> new AppUserDetails(
                                a.getId(),
                                a.getLogin(),
                                a.getPassword(),
                                UserRole.ADMIN,
                                a.getFullName()
                        ))
                        .map(this::createToken)
                )

                .orElseThrow(() -> new BadCredentialsException("Неверный логин или пароль"));
    }

    private boolean passwordMatches(String rawPassword, String storedPassword) {
        if (storedPassword == null) {
            return false;
        }

        if (rawPassword.equals(storedPassword)) {
            return true;
        }

        try {
            return passwordEncoder.matches(rawPassword, storedPassword);
        } catch (Exception e) {
            return false;
        }
    }

    private Authentication createToken(AppUserDetails user) {
        return new UsernamePasswordAuthenticationToken(
                user,
                user.getPassword(),
                user.getAuthorities()
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}