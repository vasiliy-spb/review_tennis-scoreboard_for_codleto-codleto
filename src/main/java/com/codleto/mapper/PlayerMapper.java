package com.codleto.mapper;

import com.codleto.dto.PlayerDto;
import com.codleto.entity.Player;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface PlayerMapper {

    PlayerMapper INSTANCE = Mappers.getMapper(PlayerMapper.class);
    PlayerDto toDto(Player player);
}
