package com.re.dto;

import com.re.entity.Reservation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.format.DateTimeFormatter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationDTO {

    private Long id;
    private String productName;
    private Integer reservedQuantity;
    private String statusName;
    private String createdAtFormatted;
    private String expiresAtFormatted;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public static ReservationDTO fromEntity(Reservation r) {
        ReservationDTO dto = new ReservationDTO();
        dto.setId(r.getId());
        dto.setProductName(r.getProduct() != null ? r.getProduct().getName() : "N/A");
        dto.setReservedQuantity(r.getReservedQuantity());
        dto.setStatusName(r.getStatus().name());
        dto.setCreatedAtFormatted(r.getCreatedAt().format(FORMATTER));
        dto.setExpiresAtFormatted(r.getExpiresAt().format(FORMATTER));
        return dto;
    }
}
