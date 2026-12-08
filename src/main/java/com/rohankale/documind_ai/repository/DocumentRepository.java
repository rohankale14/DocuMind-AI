package com.rohankale.documind_ai.repository;

import com.rohankale.documind_ai.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document,Long> {

}
