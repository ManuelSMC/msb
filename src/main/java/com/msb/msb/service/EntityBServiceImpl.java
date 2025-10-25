package com.msb.msb.service;

import com.msb.msb.client.EntityAClient;
import com.msb.msb.dto.EntityADTO;
import com.msb.msb.dto.EntityBDTO;
import com.msb.msb.entity.EntityB;
import com.msb.msb.entity.EntityBEntityA;
import com.msb.msb.repository.EntityBRepository;

import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EntityBServiceImpl implements EntityBService {

    @Autowired
    private EntityBRepository entityBRepository;

    @Autowired
    private EntityAClient entityAClient;

    @Override
    public List<EntityBDTO> getAll() {
        List<EntityB> entitiesB = entityBRepository.findAll();
        Set<Integer> entityAIds = entitiesB.stream()
                .flatMap(p -> p.getEntityBEntityAList().stream().map(EntityBEntityA::getEntityAId))
                .collect(Collectors.toSet());
        List<EntityADTO> entityADtos = entityAClient.getEntityAByIds(new ArrayList<>(entityAIds));
        Map<Integer, EntityADTO> entityAMap = entityADtos.stream()
                .collect(Collectors.toMap(EntityADTO::getIdEntityA, d -> d));

        return entitiesB.stream()
                .map(p -> toDto(p, entityAMap))
                .collect(Collectors.toList());
    }

    @Override
    public EntityBDTO getById(Integer id) {
        Optional<EntityB> entityB = entityBRepository.findById(id);
        if (entityB.isEmpty()) {
            throw new RuntimeException("EntityB no encontrado con ID: " + id);
        }
        Set<Integer> entityAIds = entityB.get().getEntityBEntityAList().stream()
                .map(EntityBEntityA::getEntityAId)
                .collect(Collectors.toSet());
        List<EntityADTO> entityADtos = entityAClient.getEntityAByIds(new ArrayList<>(entityAIds));
        Map<Integer, EntityADTO> entityAMap = entityADtos.stream()
                .collect(Collectors.toMap(EntityADTO::getIdEntityA, d -> d));
        return toDto(entityB.get(), entityAMap);
    }

    @Override
    public EntityBDTO create(EntityBDTO entityBDTO) {
        EntityB entityB = new EntityB();
        entityB.setNombre(entityBDTO.getNombre());

        if (entityBDTO.getEntityAIds() != null && !entityBDTO.getEntityAIds().isEmpty()) {
            List<EntityBEntityA> entityBEntityAList = entityBDTO.getEntityAIds().stream().map(id -> {
                EntityBEntityA entityBEntityA = new EntityBEntityA();
                entityBEntityA.setEntityB(entityB);
                entityBEntityA.setEntityAId(id);
                return entityBEntityA;
            }).collect(Collectors.toList());
            entityB.setEntityBEntityAList(entityBEntityAList);
        }

        EntityB savedEntityB = entityBRepository.save(entityB);
        List<EntityADTO> entityADtos = entityAClient.getEntityAByIds(entityBDTO.getEntityAIds());
        Map<Integer, EntityADTO> entityAMap = entityADtos.stream()
                .collect(Collectors.toMap(EntityADTO::getIdEntityA, d -> d));
        return toDto(savedEntityB, entityAMap);
    }

    private EntityBDTO toDto(EntityB entityB, Map<Integer, EntityADTO> entityAMap) {
        EntityBDTO dto = new EntityBDTO();
        dto.setIdEntityB(entityB.getIdEntityB());
        dto.setNombre(entityB.getNombre());
        dto.setEntityAIds(entityB.getEntityBEntityAList().stream()
                .map(EntityBEntityA::getEntityAId)
                .collect(Collectors.toList()));
        dto.setEntityAs(entityB.getEntityBEntityAList().stream()
                .map(entityBEntityA -> entityAMap.get(entityBEntityA.getEntityAId()))
                .filter(entityADTO -> entityADTO != null)
                .collect(Collectors.toList()));
        return dto;
    }
}