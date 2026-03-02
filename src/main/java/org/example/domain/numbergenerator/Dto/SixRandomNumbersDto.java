package org.example.domain.numbergenerator.Dto;

import lombok.Builder;
import org.springframework.web.servlet.tags.form.SelectTag;

import java.util.Set;

@Builder
public record SixRandomNumbersDto(Set<Integer> numbers) {
}
