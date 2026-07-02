package com.outsera.challenge.dto;

public record ProducerInterval(String producer, int interval, int previousWin, int followingWin) {
}
