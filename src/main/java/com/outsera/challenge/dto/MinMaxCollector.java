package com.outsera.challenge.dto;

import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

public class MinMaxCollector implements Collector<ProducerInterval, MinMaxAccumulator, ProducerIntervalResponse> {

    @Override
    public Supplier<MinMaxAccumulator> supplier() {
        return MinMaxAccumulator::new;
    }

    @Override
    public BiConsumer<MinMaxAccumulator, ProducerInterval> accumulator() {
        return MinMaxAccumulator::add;
    }

    @Override
    public BinaryOperator<MinMaxAccumulator> combiner() {
        return MinMaxAccumulator::merge;
    }

    @Override
    public Function<MinMaxAccumulator, ProducerIntervalResponse> finisher() {
        return acc -> new ProducerIntervalResponse(acc.getMin(), acc.getMax());
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Set.of();
    }
}
