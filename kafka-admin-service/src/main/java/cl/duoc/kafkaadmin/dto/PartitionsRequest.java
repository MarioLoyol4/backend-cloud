package cl.duoc.kafkaadmin.dto;

import jakarta.validation.constraints.Min;

public record PartitionsRequest(@Min(1) int totalPartitions) {}