package com.example.backend.models.catalogs;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

/** How the user feels while brewing. Lets reports relate mood and coffee. */
@Getter
@Setter
@NoArgsConstructor
@Audited
@Entity
@Table(name = "emotions")
public class Emotion extends CatalogEntity {

    /** Short label for compact UIs, e.g. "FEL". */
    @Column(name = "acronym", nullable = false, length = 5)
    private String acronym;

    /** Emoji shown next to the name, e.g. "😊". */
    @Column(name = "emoji", length = 16)
    private String emoji;

    /** Icon identifier for the frontend icon library (e.g. a Lucide icon name such as "smile"). */
    @Column(name = "icon_key", length = 50)
    private String iconKey;

    /** Hex color, e.g. "#F5B700". */
    @Column(name = "color_hex", length = 7)
    private String colorHex;

    @Enumerated(EnumType.STRING)
    @Column(name = "valence", nullable = false, length = 20)
    private EmotionValence valence;
}
