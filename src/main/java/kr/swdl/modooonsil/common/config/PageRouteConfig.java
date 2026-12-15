package kr.swdl.modooonsil.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 화면 주소를 정적 HTML(static/pages)로 연결하는 설정.
 *
 * <p>화면은 서버에서 렌더링하지 않고 정적 HTML을 그대로 내려준다. 데이터는 각 페이지의 JS가
 * {@code /api/**} REST API로 불러온다. 주소의 id·화면 종류(등록/상세/수정)는 {@code /js/common.js}가
 * 주소를 읽어 처리한다.
 */
@Configuration
public class PageRouteConfig implements WebMvcConfigurer {

    private static final String PAGES = "forward:/pages";

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 홈 (로그인하지 않았으면 home.js가 /landing.html로 보냄)
        page(registry, "/index.html", "/index.html");
        page(registry, "/", "/index.html");

        // 회원
        page(registry, "/login", "/member/login.html");
        page(registry, "/signup", "/member/signup.html");
        page(registry, "/mypage", "/member/mypage.html");

        // 온실
        page(registry, "/greenhouses", "/greenhouse/greenhouseList.html");
        page(registry, "/greenhouses/new", "/greenhouse/greenhouseForm.html");
        page(registry, "/greenhouses/{greenhouseId}", "/greenhouse/greenhouseDetail.html");
        page(registry, "/greenhouses/{greenhouseId}/edit", "/greenhouse/greenhouseForm.html");

        // 온실 환경변화 · 환경 이슈
        page(registry, "/greenhouses/environments", "/greenhouse/environmentChangeList.html");
        page(registry, "/environments", "/greenhouse/environmentChangeList.html");
        page(registry, "/greenhouses/environment-issues", "/greenhouse/environmentIssueList.html");
        page(registry, "/environment-issues", "/greenhouse/environmentIssueList.html");

        // 작기계획 (목록·상세·등록·수정을 한 페이지에서 JS로 전환)
        page(registry, "/cultivation-plans", "/cultivation/plan/cultivationPlanList.html");
        page(registry, "/cultivation-plans/new", "/cultivation/plan/cultivationPlanList.html");
        page(registry, "/cultivation-plans/{planId}", "/cultivation/plan/cultivationPlanList.html");
        page(registry, "/cultivation-plans/{planId}/edit", "/cultivation/plan/cultivationPlanList.html");

        // 재배일지
        page(registry, "/cultivation-diaries", "/cultivation/diary/cultivationDiaryList.html");
        page(registry, "/cultivation-diaries/new", "/cultivation/diary/cultivationDiaryForm.html");
        page(registry, "/cultivation-diaries/{diaryId}", "/cultivation/diary/cultivationDiaryDetail.html");
        page(registry, "/cultivation-diaries/{diaryId}/edit", "/cultivation/diary/cultivationDiaryForm.html");
    }

    private void page(ViewControllerRegistry registry, String path, String html) {
        registry.addViewController(path).setViewName(PAGES + html);
    }
}
