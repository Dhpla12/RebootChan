package com.rebootchan.service;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.Ban;
import com.rebootchan.domain.Board;
import com.rebootchan.domain.UserAccount;
import com.rebootchan.repository.BanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class BanService {

    private final BanRepository banRepository;

    public BanService(BanRepository banRepository) {
        this.banRepository = banRepository;
    }

    public void assertAllowed(Actor actor, Board board) {
        List<Ban> active = banRepository.findActiveForActorOnBoard(actor, board, Instant.now());
        if (!active.isEmpty()) {
            Ban ban = active.get(0);
            throw new IllegalStateException("Posting is blocked for this anonymous identity until " + ban.getExpiresAt() + ". Reason: " + ban.getReason());
        }
    }

    @Transactional
    public Ban ban(Actor actor, Board board, String reason, Duration duration, UserAccount moderator) {
        Ban ban = new Ban();
        ban.setTargetActor(actor);
        ban.setBoard(board);
        ban.setReason(reason == null || reason.isBlank() ? "Moderation action" : reason);
        ban.setExpiresAt(Instant.now().plus(duration));
        ban.setCreatedBy(moderator);
        return banRepository.save(ban);
    }
}
