package user.litvast.techtrackclient.model.dto.mapping;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import user.litvast.techtrackclient.model.AssignmentHistory;
import user.litvast.techtrackclient.model.dto.AssignmentHistoryDto;

import java.util.List;

@Mapper
public interface AssignmentHistoryMapper {

    AssignmentHistoryMapper INSTANCE = Mappers.getMapper(AssignmentHistoryMapper.class);

    AssignmentHistoryDto toDto(AssignmentHistory model);
    AssignmentHistory toModel(AssignmentHistoryDto dto);
    List<AssignmentHistoryDto> toDtos(List<AssignmentHistory> models);
    List<AssignmentHistory> toModels(List<AssignmentHistoryDto> dtos);
}
