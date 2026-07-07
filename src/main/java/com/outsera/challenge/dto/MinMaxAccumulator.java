package com.outsera.challenge.dto;

import java.util.ArrayList;
import java.util.List;

public class MinMaxAccumulator {

    private final List<ProducerInterval> minList = new ArrayList<>();
    private final List<ProducerInterval> maxList = new ArrayList<>();
    private int minValue = Integer.MAX_VALUE;
    private int maxValue = Integer.MIN_VALUE;

    void add(ProducerInterval interval) {
        int value = interval.interval();

        if (value < minValue) {
            minValue = value;
            minList.clear();
            minList.add(interval);
        } else if (value == minValue) {
            minList.add(interval);
        }

        if (value > maxValue) {
            maxValue = value;
            maxList.clear();
            maxList.add(interval);
        } else if (value == maxValue) {
            maxList.add(interval);
        }
    }

    MinMaxAccumulator merge(MinMaxAccumulator other) {
        other.minList.forEach(this::add);
        other.maxList.forEach(this::add);
        return this;
    }

    List<ProducerInterval> getMin() {
        return List.copyOf(minList);
    }

    List<ProducerInterval> getMax() {
        return List.copyOf(maxList);
    }
}