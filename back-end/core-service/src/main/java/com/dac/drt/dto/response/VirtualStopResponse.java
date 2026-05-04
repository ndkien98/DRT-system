package com.dac.drt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VirtualStopResponse {
    private Long id;
    private String name;
    private Double lat;
    private Double lng;
    private Long areaId;
}
