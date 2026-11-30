package com.example.pricing.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "uploaded_files")
@Getter
@Setter
@NoArgsConstructor
public class UploadedFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String filename;
    private String contentType;
    private long size;
    private LocalDateTime uploadedAt;
    private String uploadedBy;

    /** К какой странице расчёта относится файл: "fs", "nds", ... */
    private String page;

    @Lob
    private byte[] content;
}