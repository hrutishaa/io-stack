package com.hrutishaa.iostack.persistence;

import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemoryRepository extends JpaRepository<MemoryEntryEntity, String> {

    @Query("""
            select m from MemoryEntryEntity m
            where m.sessionId = :sessionId and m.createdAt >= :since
            order by m.createdAt desc
            """)
    List<MemoryEntryEntity> findRecent(
            @Param("sessionId") String sessionId,
            @Param("since") Instant since,
            Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from MemoryEntryEntity m where m.sessionId = :sessionId")
    void deleteBySessionId(@Param("sessionId") String sessionId);
}
