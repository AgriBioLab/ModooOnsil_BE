package kr.swdl.modooonsil.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

/**
 * API 전용 보안 설정.
 *
 * <p>화면은 FE 서버(ModooOnsil_FE)가 서빙하고, FE 서버가 {@code /api/**} 요청을 이 서버로 프록시한다.
 * 브라우저 입장에서는 같은 주소라서 세션 쿠키(JSESSIONID)를 그대로 쓴다.
 * 로그인 성공·실패 리다이렉트({@code /}, {@code /login?error})는 FE 화면 주소다.
 */
@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/members/availability").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/members").permitAll()
                        // 오류 응답(JSON)이 401로 가려지지 않게 한다.
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                // 로그인하지 않은 요청은 로그인 화면으로 보내지 않고 401만 돌려준다.
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                // 이 서버에는 화면이 없으므로 로그인 전 요청 주소를 저장해 두었다가 돌아가지 않는다.
                .requestCache(RequestCacheConfigurer::disable)
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/api/auth/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()))
                .build();
    }
}
