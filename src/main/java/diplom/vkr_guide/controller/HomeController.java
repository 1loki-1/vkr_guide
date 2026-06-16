package diplom.vkr_guide.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import diplom.vkr_guide.model.UserRole;
import diplom.vkr_guide.security.AppUserDetails;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(@AuthenticationPrincipal AppUserDetails user) {
        if (user == null) {
            return "redirect:/login";
        }
        if (user.getRole() == UserRole.STUDENT) {
            return "redirect:/student";
        }
        return "redirect:/teacher";
    }
}
