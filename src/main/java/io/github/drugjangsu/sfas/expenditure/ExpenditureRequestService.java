package io.github.drugjangsu.sfas.expenditure;

import java.util.List;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenditureRequestService {

    private final ExpenditureRequestRepository requestRepository;
    private final UserRepository userRepository;

    public ExpenditureRequestService(ExpenditureRequestRepository requestRepository,
                                     UserRepository userRepository) {
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ExpenditureResponse create(Long actorId, ExpenditureCreateRequest body) {
        User requester = userRepository.findById(actorId)
                .orElseThrow(() -> new IllegalArgumentException("행위자를 찾을 수 없습니다: " + actorId));

        ExpenditureRequest request = new ExpenditureRequest(
                requester, body.title(), body.category(), body.amount(), body.reason());

        ExpenditureRequest saved = requestRepository.save(request);

        return ExpenditureResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public ExpenditureResponse get(Long actorId, Long requestId) {
        ExpenditureRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException(requestId));

        return ExpenditureResponse.from(request);
    }

    @Transactional(readOnly = true)
    public List<ExpenditureResponse> listMine(Long actorId) {
        return requestRepository.findByRequesterIdOrderByIdDesc(actorId)
                .stream()
                .map(ExpenditureResponse::from)
                .toList();
    }


}
