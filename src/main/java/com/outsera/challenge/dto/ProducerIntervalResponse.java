package com.outsera.challenge.dto;

import java.util.List;

public record ProducerIntervalResponse(List<ProducerInterval> min, List<ProducerInterval> max) {
}