package kr.swdl.modooonsil.member.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.swdl.modooonsil.member.dto.CertificationRequest;
import kr.swdl.modooonsil.member.dto.ErrorResponse;
import kr.swdl.modooonsil.member.dto.FarmProfileUpdateRequest;
import kr.swdl.modooonsil.member.dto.MemberPasswordChangeRequest;
import kr.swdl.modooonsil.member.dto.MemberProfileUpdateRequest;
import kr.swdl.modooonsil.member.dto.MemberRegistrationRequest;
import kr.swdl.modooonsil.member.dto.MemberResponse;
import kr.swdl.modooonsil.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;

/** {@link MemberRestController}의 Swagger 문서. 로그인·로그아웃은 {@link AuthApiDocsConfig}에 있다. */
@Tag(name = MemberApiDocs.TAG, description = "회원가입, 로그인, 내 정보·농장 정보 관리")
public interface MemberApiDocs {

    String TAG = "01. 인증·회원";

    @Operation(summary = "내 정보 조회")
    @ApiResponse(responseCode = "200", description = "로그인한 회원 정보")
    ResponseEntity<MemberResponse> currentMember(@Parameter(hidden = true) CustomUserDetails userDetails);

    @SecurityRequirements // 공개 API: 자물쇠 없음
    @Operation(summary = "아이디·이메일 사용 가능 여부",
            description = "username 또는 email 중 하나를 보낸다. 사용할 수 있으면 true.")
    @ApiResponse(responseCode = "200", description = "true: 사용 가능, false: 이미 사용 중")
    ResponseEntity<Boolean> availability(
            @Parameter(description = "확인할 아이디", example = "farmer01") String username,
            @Parameter(description = "확인할 이메일", example = "farmer01@example.com") String email);

    @Operation(summary = "농장 정보 수정")
    @ApiResponse(responseCode = "200", description = "수정된 회원 정보")
    @ApiResponse(responseCode = "400", description = "입력값 오류")
    ResponseEntity<MemberResponse> updateFarmProfile(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                     FarmProfileUpdateRequest request);

    @Operation(summary = "회원 정보 수정", description = "이름, 이메일, 연락처를 수정한다.")
    @ApiResponse(responseCode = "200", description = "수정된 회원 정보")
    @ApiResponse(responseCode = "400", description = "입력값 오류")
    @ApiResponse(responseCode = "409", description = "이미 사용 중인 이메일",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    ResponseEntity<MemberResponse> updateMemberProfile(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                       MemberProfileUpdateRequest request);

    @Operation(summary = "농업인 인증 요청", description = "사업자등록번호를 보내 인증을 요청한다.")
    @ApiResponse(responseCode = "200", description = "인증 상태가 '인증 대기중'으로 바뀐 회원 정보")
    @ApiResponse(responseCode = "400", description = "입력값 오류")
    @ApiResponse(responseCode = "409", description = "이미 신청했거나 인증된 회원")
    ResponseEntity<MemberResponse> requestCertification(@Parameter(hidden = true) CustomUserDetails userDetails,
                                                        CertificationRequest request);

    @Operation(summary = "비밀번호 변경")
    @ApiResponse(responseCode = "204", description = "변경 완료")
    @ApiResponse(responseCode = "400", description = "입력값 오류")
    @ApiResponse(responseCode = "409", description = "현재 비밀번호가 일치하지 않음")
    ResponseEntity<Void> changePassword(@Parameter(hidden = true) CustomUserDetails userDetails,
                                        MemberPasswordChangeRequest request);

    @SecurityRequirements // 공개 API: 자물쇠 없음
    @Operation(summary = "회원가입")
    @ApiResponse(responseCode = "201", description = "가입 완료")
    @ApiResponse(responseCode = "400", description = "입력값 오류")
    @ApiResponse(responseCode = "409", description = "이미 사용 중인 아이디 또는 이메일",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    ResponseEntity<Void> register(MemberRegistrationRequest request);
}
