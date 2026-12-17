package kr.swdl.modooonsil.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Schema(description = "회원 정보")
@Getter
@Builder
public class MemberResponse {
    @Schema(description = "회원 ID", example = "1")
    private final String id;
    @Schema(description = "아이디", example = "farmer01")
    private final String username;
    @Schema(description = "대표자 이름", example = "김농부")
    private final String displayName;
    @Schema(description = "농장 이름", example = "새싹농장")
    private final String farmName;
    @Schema(description = "농업인 인증 상태", example = "미인증", allowableValues = {"미인증", "인증 대기중", "인증"})
    private final String certification;
    @Schema(description = "사업자등록번호", example = "123-45-67890")
    private final String businessNumber;
    @Schema(description = "이메일", example = "farmer01@example.com")
    private final String email;
    @Schema(description = "연락처", example = "010-1234-5678")
    private final String phone;
    @Schema(description = "농장 주소", example = "충청남도 천안시 동남구 1")
    private final String address;
    @Schema(description = "농장 상세 주소", example = "2동")
    private final String addressDetail;
    @Schema(description = "주 작물", example = "국화")
    private final String mainCrop;
    @Schema(description = "농장 소개", example = "국화와 장미를 재배합니다.")
    private final String description;
    @Schema(description = "가입 시각", example = "2026-12-01T09:00:00")
    private final LocalDateTime createdAt;
}
