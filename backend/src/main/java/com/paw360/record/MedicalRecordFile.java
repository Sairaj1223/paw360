package com.paw360.record;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** The uploaded file of one medical record. */
@Entity
@Table(name = "medical_record_files")
public class MedicalRecordFile {

    @Id
    private Long recordId;

    @Column(nullable = false)
    private byte[] content;

    protected MedicalRecordFile() {
        // Hibernate needs an empty constructor.
    }

    public MedicalRecordFile(Long recordId, byte[] content) {
        this.recordId = recordId;
        this.content = content;
    }

    public byte[] getContent() { return content; }
}
