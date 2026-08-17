package com.gestionstock.formateurexterne;

import jakarta.persistence.*;
import lombok.*;
import com.gestionstock.formateur.Formateur;
import lombok.experimental.SuperBuilder;
@Entity
@Table(name = "formateurexterne")
@DiscriminatorValue("FORMATEUREXTERNE")
@PrimaryKeyJoinColumn
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class FormateurExterne extends Formateur {

    @Column(nullable = false)
    private Double tarifJournalier;

}
