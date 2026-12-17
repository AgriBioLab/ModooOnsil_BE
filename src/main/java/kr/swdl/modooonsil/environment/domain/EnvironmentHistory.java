package kr.swdl.modooonsil.environment.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.swdl.modooonsil.common.BaseEntity;
import lombok.*;

import java.time.LocalDateTime;

@Schema(description = "환경 측정값")
@Getter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class EnvironmentHistory {
    @Schema(description = "환경 이력 ID", example = "1")
    private Long environmentHistoryId;
    @Schema(description = "작기 ID", example = "1")
    private Long planId;
    @Schema(description = "측정 시각", example = "2026-12-17T08:00:00")
    private LocalDateTime measuredAt;
    @Schema(description = "온도(°C)", example = "18.5")
    private Double temperature;
    @Schema(description = "습도(%)", example = "65")
    private Double humidity;
    @Schema(description = "CO2(ppm)", example = "650")
    private Double co2;
    @Schema(description = "일사량", example = "450")
    private Double radiation;
    @Schema(description = "광량", example = "300")
    private Double light;
    @Schema(description = "지온(°C)", example = "20")
    private Double soilTemperature;
    @Schema(description = "토양 수분(%)", example = "55")
    private Double soilMoisture;
    @Schema(description = "토양 EC", example = "1.8")
    private Double soilEc;
    @Schema(description = "토양 pH", example = "6")
    private Double soilPh;
}
