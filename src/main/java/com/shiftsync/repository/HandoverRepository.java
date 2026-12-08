
package com.shiftsync.repository;

import com.shiftsync.model.Handover;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HandoverRepository
        extends JpaRepository<Handover, Long> {

    List<Handover> findAllByOrderByCreatedAtDesc();

    List<Handover> findByStatusOrderByCreatedAtDesc(
        String status
    );

    List<Handover> findByStatusInOrderByCreatedAtDesc(
        List<String> statuses
    );
}
