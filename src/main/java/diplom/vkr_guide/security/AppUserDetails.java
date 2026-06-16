package diplom.vkr_guide.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import diplom.vkr_guide.model.UserRole;

public class AppUserDetails implements UserDetails {

    private final Integer userId;
    private final String login;
    private final String password;
    private final UserRole role;
    private final String displayName;

    public AppUserDetails(Integer userId, String login, String password, UserRole role, String displayName) {
        this.userId = userId;
        this.login = login;
        this.password = password;
        this.role = role;
        this.displayName = displayName;
    }

    public Integer getUserId() {
        return userId;
    }

    public UserRole getRole() {
        return role;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return login;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}