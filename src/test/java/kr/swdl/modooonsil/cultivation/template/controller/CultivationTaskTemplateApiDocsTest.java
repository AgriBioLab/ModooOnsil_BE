package kr.swdl.modooonsil.cultivation.template.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Swagger는 기본으로 꺼져 있어 이 테스트에서만 켠다. */
@SpringBootTest(properties = "springdoc.api-docs.enabled=true")
@AutoConfigureMockMvc
class CultivationTaskTemplateApiDocsTest {
    private static final String LIST = "$.paths['/api/task-templates']";
    private static final String AVAILABILITY = "$.paths['/api/task-templates/availability']";
    private static final String DETAIL = "$.paths['/api/task-templates/{templateId}']";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void 작업_템플릿_API_6개가_문서에_나온다() throws Exception {
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath(LIST + ".length()").value(2))
                .andExpect(jsonPath(LIST + ".get.responses['200']").exists())
                .andExpect(jsonPath(LIST + ".post.responses['201']").exists())
                .andExpect(jsonPath(AVAILABILITY + ".length()").value(1))
                .andExpect(jsonPath(AVAILABILITY + ".get.responses['200']").exists())
                .andExpect(jsonPath(DETAIL + ".length()").value(3))
                .andExpect(jsonPath(DETAIL + ".get.responses['200']").exists())
                .andExpect(jsonPath(DETAIL + ".put.responses['200']").exists())
                .andExpect(jsonPath(DETAIL + ".delete.responses['204']").exists());
    }
}
