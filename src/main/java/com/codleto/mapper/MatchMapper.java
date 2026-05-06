package com.codleto.mapper;

import com.codleto.dto.MatchDto;
import com.codleto.entity.Match;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(uses = PlayerMapper.class)
public interface MatchMapper {

    MatchMapper INSTANCE = Mappers.getMapper(MatchMapper.class);
    MatchDto toDto(Match match);
}
