package org.example.backend.score;

import java.io.IOException;
import java.io.UncheckedIOException;
import org.example.backend.score.model.Score;
import org.example.backend.score.model.ScoreRequestDto;
import org.example.backend.score.model.ScoreResponseDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.web.multipart.MultipartFile;

@Mapper(componentModel = "spring")
public interface ScoreMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "title", source = "title")
    @Mapping(target = "composer", source = "composer")
    @Mapping(target = "content", source = "file", qualifiedByName = "fileToBytes")
    @Mapping(target = "fileName", source = "file.originalFilename")
    Score fromDto(ScoreRequestDto dto);

    ScoreResponseDto toDto(Score score);

    @Named("fileToBytes")
    default byte[] fileToBytes(MultipartFile file) {
        if (file == null) {
            return null;
        }
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read uploaded file", e);
        }
    }
}
