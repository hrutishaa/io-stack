package com.hrutishaa.iostack.persistence;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OcrDocumentRepository extends JpaRepository<OcrDocumentEntity, String> {

    List<OcrDocumentEntity> findBySessionIdOrderByCapturedAtDesc(String sessionId, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from OcrDocumentEntity d where d.sessionId = :sessionId")
    void deleteBySessionId(@Param("sessionId") String sessionId);
}
