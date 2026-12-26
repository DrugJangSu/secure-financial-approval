package io.github.drugjangsu.sfas.expenditure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenditureRequestRepository extends JpaRepository<ExpenditureRequest, Long> {

    List<ExpenditureRequest> findByRequesterIdOrderByIdDesc(Long requesterId);
}