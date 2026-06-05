package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.ClinicalDocumentAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClinicalDocumentAttachmentRepository extends JpaRepository<ClinicalDocumentAttachment, Long> {
}
