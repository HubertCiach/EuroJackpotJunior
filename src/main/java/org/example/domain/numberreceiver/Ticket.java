package org.example.domain.numberreceiver;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
@Document
record Ticket(@Id String hash, LocalDateTime drawDate, Set<Integer> mainNumbers, Set<Integer> euroNumbers) {
}
