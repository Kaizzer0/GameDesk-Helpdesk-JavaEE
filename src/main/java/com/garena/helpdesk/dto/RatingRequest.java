package com.garena.helpdesk.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class RatingRequest {
    @Min(1) @Max(5) private int score;
    private String comment;
}
