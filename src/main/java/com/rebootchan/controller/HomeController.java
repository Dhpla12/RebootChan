package com.rebootchan.controller;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.BoardStatus;
import com.rebootchan.domain.PostStatus;
import com.rebootchan.repository.BoardRepository;
import com.rebootchan.repository.ThreadPostRepository;
import com.rebootchan.service.AccountService;
import com.rebootchan.service.ActorService;
import com.rebootchan.service.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final BoardRepository boardRepository;
    private final ThreadPostRepository threadPostRepository;
    private final ActorService actorService;
    private final AccountService accountService;
    private final CurrentUserService currentUserService;

    public HomeController(
        BoardRepository boardRepository,
        ThreadPostRepository threadPostRepository,
        ActorService actorService,
        AccountService accountService,
        CurrentUserService currentUserService
    ) {
        this.boardRepository = boardRepository;
        this.threadPostRepository = threadPostRepository;
        this.actorService = actorService;
        this.accountService = accountService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/")
    public String index(HttpServletRequest request, HttpServletResponse response, Model model) {
        Actor actor = actorService.currentActor(request, response);
        model.addAttribute("boards", boardRepository.findByStatusOrderBySlugAsc(BoardStatus.ACTIVE));
        model.addAttribute("threadCount", threadPostRepository.findTop100ByStatusOrderByCreatedAtAsc(PostStatus.VISIBLE).size());
        model.addAttribute("actor", actor);
        model.addAttribute("canRegister", accountService.canRegister(actor));
        model.addAttribute("remainingPosts", accountService.remainingPosts(actor));
        model.addAttribute("currentUser", currentUserService.currentUser().orElse(null));
        return "index";
    }
}
