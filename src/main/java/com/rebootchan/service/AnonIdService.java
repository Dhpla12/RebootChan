package com.rebootchan.service;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.ThreadPost;
import org.springframework.stereotype.Service;

@Service
public class AnonIdService {

    private final HashingService hashingService;

    public AnonIdService(HashingService hashingService) {
        this.hashingService = hashingService;
    }

    public String forThread(Actor actor, ThreadPost thread) {
        return hashingService.hmacShortId("thread:" + thread.getId() + ":actor:" + actor.getId());
    }
}
