package kr.swdl.modooonsil.common.swagger;

import org.hibernate.validator.HibernateValidatorConfiguration;
import org.springframework.boot.validation.autoconfigure.ValidationConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 컨트롤러가 Swagger 문서 인터페이스(*ApiDocs)를 구현해도 검증이 동작하게 한다.
 *
 * <p>Hibernate Validator는 인터페이스 메서드를 구현한 메서드의 파라미터에 검증(@Positive, @Valid 등)을 새로 다는 것을
 * 막는다(HV000151). 검증은 지금처럼 컨트롤러에 두고 문서 인터페이스에는 Swagger 어노테이션만 두기 위해 이 제한을 푼다.
 */
@Configuration
public class ApiDocsValidationConfig {

    @Bean
    public ValidationConfigurationCustomizer allowParameterConstraintsOnApiDocsImplementations() {
        return configuration -> {
            if (configuration instanceof HibernateValidatorConfiguration hibernate) {
                hibernate.allowOverridingMethodAlterParameterConstraint(true);
            }
        };
    }
}
