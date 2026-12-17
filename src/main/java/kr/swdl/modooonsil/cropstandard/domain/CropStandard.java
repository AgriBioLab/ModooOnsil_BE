package kr.swdl.modooonsil.cropstandard.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Schema(description = "생육단계별 환경 기준")
@Getter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CropStandard {
    @Schema(description = "작물 ID", example = "1")
    private Long cropId;
    public String cropName;
    public String varietyName;
    @Schema(description = "재배 기준 ID", example = "1")
    private Long standardId;
    @Schema(description = "생육단계", example = "영양생장기")
    private String growthStage;
    @Schema(description = "생육단계 순서(1부터)", example = "1")
    private Integer stageOrder;
    @Schema(description = "생육단계 기간(일)", example = "30")
    private Integer stageDurationDays;
    @Schema(description = "주간 온도 최소(°C)")
    private Double dayTempMin;
    @Schema(description = "주간 온도 최대(°C)")
    private Double dayTempMax;
    @Schema(description = "야간 온도 최소(°C)")
    private Double nightTempMin;
    @Schema(description = "야간 온도 최대(°C)")
    private Double nightTempMax;
    @Schema(description = "습도 최소(%)")
    private Double humidityMin;
    @Schema(description = "습도 최대(%)")
    private Double humidityMax;
    @Schema(description = "CO2 최소(ppm)")
    private Double co2Min;
    @Schema(description = "CO2 최대(ppm)")
    private Double co2Max;
    @Schema(description = "일사량 최소")
    private Double radiationMin;
    @Schema(description = "일사량 최대")
    private Double radiationMax;
    @Schema(description = "광량 최소")
    private Double lightMin;
    @Schema(description = "광량 최대")
    private Double lightMax;
    @Schema(description = "지온 최소(°C)")
    private Double soilTempMin;
    @Schema(description = "지온 최대(°C)")
    private Double soilTempMax;
    @Schema(description = "토양 수분 최소(%)")
    private Double soilMoistureMin;
    @Schema(description = "토양 수분 최대(%)")
    private Double soilMoistureMax;
    @Schema(description = "토양 EC 최소")
    private Double soilEcMin;
    @Schema(description = "토양 EC 최대")
    private Double soilEcMax;
    @Schema(description = "토양 pH 최소")
    private Double soilPhMin;
    @Schema(description = "토양 pH 최대")
    private Double soilPhMax;
}
