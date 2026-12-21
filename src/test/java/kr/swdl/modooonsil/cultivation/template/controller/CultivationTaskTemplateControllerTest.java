package kr.swdl.modooonsil.cultivation.template.controller;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import kr.swdl.modooonsil.cultivation.template.domain.vo.TaskTemplate;
import kr.swdl.modooonsil.cultivation.template.repository.CultivationTaskTemplateRepository;
import kr.swdl.modooonsil.security.jwt.JwtProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CultivationTaskTemplateControllerTest {
    private static final String URL = "/api/task-templates";
    private static final String USERNAME = "seed_workflow_rose";
    private static final long MEMBER_ID = 940001L;
    private static final long TEMPLATE_ID = 940001L;
    private static final long OTHER_MEMBER_TEMPLATE_ID = 940004L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private CultivationTaskTemplateRepository templates;

    @Test
    void 토큰이_없으면_401() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    @Test
    void 검색어_없이_내_템플릿_목록을_조회한다() throws Exception {
        perform(get(URL)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].templateId").value(940002));
    }

    @Test
    void 검색어로_내_템플릿_목록을_조회한다() throws Exception {
        perform(get(URL).param("keyword", "관수")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].templateId").value(TEMPLATE_ID));
    }

    @Test
    void 템플릿_이름을_쓸_수_있는지_확인한다() throws Exception {
        perform(get(URL + "/availability").param("templateName", "오후 관수"))
                .andExpect(status().isOk()).andExpect(content().string("true"));
        perform(get(URL + "/availability").param("templateName", "오전 관수"))
                .andExpect(status().isOk()).andExpect(content().string("false"));
        perform(get(URL + "/availability").param("templateName", "오전 관수")
                .param("excludeId", String.valueOf(TEMPLATE_ID)))
                .andExpect(status().isOk()).andExpect(content().string("true"));
        perform(get(URL + "/availability").param("templateName", " ")).andExpect(status().isBadRequest());
        perform(get(URL + "/availability")).andExpect(status().isBadRequest());
    }

    @Test
    void 내_템플릿을_상세_조회한다() throws Exception {
        perform(get(URL + "/" + TEMPLATE_ID)).andExpect(status().isOk())
                .andExpect(jsonPath("$.templateName").value("오전 관수"));
    }

    @Test
    void 없거나_다른_회원의_템플릿을_조회하면_404() throws Exception {
        perform(get(URL + "/999999")).andExpect(status().isNotFound());
        perform(get(URL + "/" + OTHER_MEMBER_TEMPLATE_ID)).andExpect(status().isNotFound());
    }

    @Test
    void 템플릿을_등록한다() throws Exception {
        String templateId = perform(json(post(URL), "오후 관수")).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        assertThat(templates.findByMemberIdAndTemplateId(MEMBER_ID, Long.valueOf(templateId)).getTemplateName())
                .isEqualTo("오후 관수");
    }

    @Test
    void 잘못된_입력으로_등록하면_400() throws Exception {
        perform(json(post(URL), " ")).andExpect(status().isBadRequest());
    }

    @Test
    void 이미_있는_이름으로_등록하면_409() throws Exception {
        perform(json(post(URL), "오전 관수")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("이미 존재하는 템플릿 이름입니다."));
    }

    @Test
    void 주소의_ID에_해당하는_템플릿을_수정한다() throws Exception {
        perform(json(put(URL + "/" + TEMPLATE_ID), "저녁 관수")).andExpect(status().isOk())
                .andExpect(jsonPath("$.templateId").value(TEMPLATE_ID))
                .andExpect(jsonPath("$.templateName").value("저녁 관수"));

        TaskTemplate updated = templates.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID);
        assertThat(updated.getTemplateName()).isEqualTo("저녁 관수");
    }

    @Test
    void 이름을_그대로_두고_수정할_수_있다() throws Exception {
        perform(json(put(URL + "/" + TEMPLATE_ID), "오전 관수")).andExpect(status().isOk());
    }

    @Test
    void 수정할_수_없는_요청은_이유별_상태_코드를_준다() throws Exception {
        perform(json(put(URL + "/" + TEMPLATE_ID), " ")).andExpect(status().isBadRequest());
        perform(json(put(URL + "/" + TEMPLATE_ID), "주간 방제")).andExpect(status().isConflict());
        perform(json(put(URL + "/" + OTHER_MEMBER_TEMPLATE_ID), "저녁 관수")).andExpect(status().isNotFound());
    }

    @Test
    void 내_템플릿을_삭제한다() throws Exception {
        perform(delete(URL + "/" + TEMPLATE_ID)).andExpect(status().isNoContent());

        assertThat(templates.findByMemberIdAndTemplateId(MEMBER_ID, TEMPLATE_ID)).isNull();
    }

    @Test
    void 없거나_다른_회원의_템플릿을_삭제하면_404() throws Exception {
        perform(delete(URL + "/999999")).andExpect(status().isNotFound());
        perform(delete(URL + "/" + OTHER_MEMBER_TEMPLATE_ID)).andExpect(status().isNotFound());
    }

    private ResultActions perform(MockHttpServletRequestBuilder request) throws Exception {
        String token = JWT.create().withClaim("username", USERNAME)
                .withExpiresAt(new Date(System.currentTimeMillis() + 60_000))
                .sign(Algorithm.HMAC512(jwtProperties.secretKey()));
        return mockMvc.perform(request.header(jwtProperties.headerName(), jwtProperties.bearerPrefix() + token));
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String templateName) {
        return request.contentType(MediaType.APPLICATION_JSON).content("""
                {"templateName":"%s","taskName":"양액 관수","taskType":"관수","taskContent":"점적 10분"}
                """.formatted(templateName));
    }
}
