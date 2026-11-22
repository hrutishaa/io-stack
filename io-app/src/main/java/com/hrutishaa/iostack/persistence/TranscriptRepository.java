package com.hrutishaa.iostack.persistence;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TranscriptRepository extends JpaRepository<TranscriptEntity, String> {

    List<TranscriptEntity> findBySessionIdOrderByEndedAtDesc(String sessionId, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from TranscriptEntity t where t.sessionId = :sessionId")
    void deleteBySessionId(@Param("sessionId") String sessionId);
}
