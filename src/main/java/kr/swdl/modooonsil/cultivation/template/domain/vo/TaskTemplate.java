package kr.swdl.modooonsil.cultivation.template.domain.vo;

import kr.swdl.modooonsil.common.BaseEntity;
import lombok.*;

@Getter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TaskTemplate extends BaseEntity {
    private Long templateId;
    private Long memberId;
    private String templateName;
    private String taskName;
    private String taskType;
    private String taskContent;
}
