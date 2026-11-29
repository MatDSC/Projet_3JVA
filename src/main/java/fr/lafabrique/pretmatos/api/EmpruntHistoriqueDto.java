package fr.lafabrique.pretmatos.api;

import java.util.List;

public record EmpruntHistoriqueDto(
        List<EmpruntDto> content,
        PageInfo page
) {
    public record PageInfo(
            int size,
            int number,
            long totalElements,
            int totalPages
    ) {
    }
}
