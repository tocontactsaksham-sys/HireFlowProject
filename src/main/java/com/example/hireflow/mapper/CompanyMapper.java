package com.example.hireflow.mapper;

import com.example.hireflow.dto.request.CompanyRequest;
import com.example.hireflow.dto.response.CompanyResponse;
import com.example.hireflow.model.Company;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CompanyMapper {

    @Mapping(target = "recruiterId",  source = "recruiter.id")
    @Mapping(target = "recruiterName", source = "recruiter.name")
    @Mapping(target = "jobCount", expression = "java(company.getJobPosts() != null ? company.getJobPosts().size() : 0)")
    CompanyResponse toResponse(Company company);

    @Mapping(target = "id",         ignore = true)
    @Mapping(target = "recruiter",  ignore = true)
    @Mapping(target = "jobPosts",   ignore = true)
    @Mapping(target = "createdAt",  ignore = true)
    @Mapping(target = "updatedAt",  ignore = true)
    @Mapping(target = "createdBy",  ignore = true)
    Company toEntity(CompanyRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",         ignore = true)
    @Mapping(target = "recruiter",  ignore = true)
    @Mapping(target = "jobPosts",   ignore = true)
    @Mapping(target = "createdAt",  ignore = true)
    @Mapping(target = "updatedAt",  ignore = true)
    @Mapping(target = "createdBy",  ignore = true)
    void updateFromRequest(CompanyRequest request, @MappingTarget Company company);
}
