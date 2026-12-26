package io.github.drugjangsu.sfas.expenditure;

import io.github.drugjangsu.sfas.actor.CurrentActorProvider;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requests")
public class ExpenditureRequestController {
    private final ExpenditureRequestService requestService;
    private final CurrentActorProvider currentActorProvider;

    public ExpenditureRequestController(ExpenditureRequestService requestService,
                                        CurrentActorProvider currentActorProvider) {
        this.requestService = requestService;
        this.currentActorProvider = currentActorProvider;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenditureResponse create(@RequestBody ExpenditureCreateRequest body) {
        Long actorId = currentActorProvider.currentActorId();
        return requestService.create(actorId, body);
    }

}
