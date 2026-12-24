package com.paw360.record;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

/** The details of one uploaded document. The file itself is in MedicalRecordFile. */
@Entity
@Table(name = "medical_records")
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long petId;

    @Column(nullable = false, length = 100)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RecordType type;

    @Column(nullable = false)
    private LocalDate recordDate;

    @Column(nullable = false, length = 200)
    private String fileName;

    @Column(nullable = false, length = 50)
    private String contentType;

    @Column(nullable = false)
    private Long sizeBytes;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected MedicalRecord() {
        // Hibernate needs an empty constructor.
    }

    public MedicalRecord(Long petId, String title, RecordType type, LocalDate recordDate,
            String fileName, String contentType, long sizeBytes) {
        this.petId = petId;
        this.title = title;
        this.type = type;
        this.recordDate = recordDate;
        this.fileName = fileName;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public RecordType getType() { return type; }
    public LocalDate getRecordDate() { return recordDate; }
    public String getFileName() { return fileName; }
    public String getContentType() { return contentType; }
    public Long getSizeBytes() { return sizeBytes; }
}
