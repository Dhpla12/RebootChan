package com.rebootchan.controller;

import com.rebootchan.domain.Actor;
import com.rebootchan.service.AccountService;
import com.rebootchan.service.ActorService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountController {

    private final ActorService actorService;
    private final AccountService accountService;

    public AccountController(ActorService actorService, AccountService accountService) {
        this.actorService = actorService;
        this.accountService = accountService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/account/register")
    public String register(HttpServletRequest request, HttpServletResponse response, Model model) {
        Actor actor = actorService.currentActor(request, response);
        model.addAttribute("canRegister", accountService.canRegister(actor));
        model.addAttribute("remainingPosts", accountService.remainingPosts(actor));
        return "register";
    }

    @PostMapping("/account/register")
    public String registerPost(
        @RequestParam String username,
        @RequestParam String password,
        HttpServletRequest request,
        HttpServletResponse response,
        RedirectAttributes redirectAttributes
    ) {
        Actor actor = actorService.currentActor(request, response);
        try {
            accountService.register(actor, username, password);
            redirectAttributes.addFlashAttribute("notice", "Account created. You can log in now.");
            return "redirect:/login";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/account/register";
        }
    }
}
