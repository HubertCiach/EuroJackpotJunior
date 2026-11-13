package org.example.domain.resultchecker;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "draw_processing")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DrawProcessing {

    @Id
    private LocalDateTime drawDate;

    private DrawProcessingStatus status;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private String errorMessage;
}
