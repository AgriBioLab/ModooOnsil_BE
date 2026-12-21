package kr.swdl.modooonsil.cultivation.template.repository;

import kr.swdl.modooonsil.cultivation.template.domain.vo.TaskTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CultivationTaskTemplateRepository {

    List<TaskTemplate> findAllByMemberIdAndSearchText(Long memberId, String searchText);

    TaskTemplate findByMemberIdAndTemplateId(
            @Param("memberId") Long memberId,
            @Param("templateId") Long templateId);

    int updateTaskTemplate(TaskTemplate taskTemplate);

    int deleteTaskTemplate(@Param("memberId") Long memberId,
                           @Param("templateId") Long templateId);

    void addTaskTemplate(TaskTemplate taskTemplate);

    boolean existTemplateName(TaskTemplate taskTemplate);
}
