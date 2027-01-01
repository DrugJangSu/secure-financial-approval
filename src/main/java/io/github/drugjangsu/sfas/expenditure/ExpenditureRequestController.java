package io.github.drugjangsu.sfas.expenditure;
import io.github.drugjangsu.sfas.actor.CurrentActorProvider;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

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
    public ExpenditureResponse create(@Valid @RequestBody ExpenditureCreateRequest body) {
        Long actorId = currentActorProvider.currentActorId();
        return requestService.create(actorId, body);
    }

    @GetMapping("/mine")
    public List<ExpenditureResponse> listMine() {
        Long actorId = currentActorProvider.currentActorId();
        return requestService.listMine(actorId);
    }

    @GetMapping("/{id}")
    public ExpenditureDetailResponse get(@PathVariable Long id) {
        Long actorId = currentActorProvider.currentActorId();
        return requestService.get(actorId, id);
    }

    @PutMapping("/{id}")
    public ExpenditureResponse update(@PathVariable Long id,
                                      @Valid @RequestBody ExpenditureUpdateRequest body) {
        Long actorId = currentActorProvider.currentActorId();
        return requestService.update(actorId, id, body);
    }

    @PostMapping("/{id}/submit")
    public ExpenditureResponse submit(@PathVariable Long id) {
        Long actorId = currentActorProvider.currentActorId();
        return requestService.submit(actorId, id);
    }

    @PostMapping("/{id}/cancel")
    public ExpenditureResponse cancel(@PathVariable Long id) {
        Long actorId = currentActorProvider.currentActorId();
        return requestService.cancel(actorId, id);
    }
}
