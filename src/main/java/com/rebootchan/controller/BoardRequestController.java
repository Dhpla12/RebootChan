package com.rebootchan.controller;

import com.rebootchan.domain.Actor;
import com.rebootchan.service.ActorService;
import com.rebootchan.service.BoardRequestService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BoardRequestController {

    private final ActorService actorService;
    private final BoardRequestService boardRequestService;

    public BoardRequestController(ActorService actorService, BoardRequestService boardRequestService) {
        this.actorService = actorService;
        this.boardRequestService = boardRequestService;
    }

    @GetMapping("/channels/request")
    public String form(Model model) {
        return "channel-request";
    }

    @PostMapping("/channels/request")
    public String submit(
        @RequestParam String slug,
        @RequestParam String name,
        @RequestParam String contentDescription,
        @RequestParam String rationale,
        HttpServletRequest request,
        HttpServletResponse response,
        RedirectAttributes redirectAttributes
    ) {
        Actor actor = actorService.currentActor(request, response);
        try {
            boardRequestService.submit(actor, slug, name, contentDescription, rationale);
            redirectAttributes.addFlashAttribute("notice", "Channel request submitted for moderator review.");
            return "redirect:/";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/channels/request";
        }
    }
}
