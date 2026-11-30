package cl.duoc.kafkaadmin.dto;

import java.util.Map;

public record ConsumerGroupInfoResponse(String groupId, String state,
                                        Map<String, Long> lagPorParticion, long lagTotal) {}