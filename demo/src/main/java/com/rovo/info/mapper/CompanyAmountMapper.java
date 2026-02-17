package com.rovo.info.mapper;

import com.rovo.info.dto.CompanyAmountDTO;
import com.rovo.info.entity.CompanyAmount;

import java.util.List;

public class CompanyAmountMapper {

    // Private constructor to prevent instantiation
    private CompanyAmountMapper() {
        throw new UnsupportedOperationException("Utility class");
    }


    // Convert DTO → Entity
    public static CompanyAmount toEntity(CompanyAmountDTO dto) {

        if (dto == null) {
            return null;
        }

        return CompanyAmount.builder()
                .id(dto.getId())
                .srNo(dto.getSrNo())
                .companyName(dto.getCompanyName())
                .amount(dto.getAmount())
                .entryDate(dto.getEntryDate())
                .build();
    }


    // Convert Entity → DTO
    public static CompanyAmountDTO toDTO(CompanyAmount entity) {

        if (entity == null) {
            return null;
        }

        return CompanyAmountDTO.builder()
                .id(entity.getId())
                .srNo(entity.getSrNo())
                .companyName(entity.getCompanyName())
                .amount(entity.getAmount())
                .entryDate(entity.getEntryDate())
                .build();
    }


    // Convert List DTO → List Entity
    public static List<CompanyAmount> toEntityList(List<CompanyAmountDTO> dtoList) {

        if (dtoList == null) {
            return null;
        }

        return dtoList.stream()
                .map(CompanyAmountMapper::toEntity)
                .toList();
    }


    // Convert List Entity → List DTO
    public static List<CompanyAmountDTO> toDTOList(List<CompanyAmount> entityList) {

        if (entityList == null) {
            return null;
        }

        return entityList.stream()
                .map(CompanyAmountMapper::toDTO)
                .toList();
    }

}
