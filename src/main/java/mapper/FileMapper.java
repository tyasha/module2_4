package mapper;

import dto.FileDto;
import model.File;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface FileMapper {

    FileMapper INSTANCE = Mappers.getMapper(FileMapper.class);

    FileDto toDto(File file);

    File toEntity(FileDto dto);
}
