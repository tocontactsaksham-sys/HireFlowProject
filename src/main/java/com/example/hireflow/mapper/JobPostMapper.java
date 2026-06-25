package com.example.hireflow.mapper;

import com.example.hireflow.dto.request.JobPostRequest;
import com.example.hireflow.dto.response.JobPostResponse;
import com.example.hireflow.model.JobPost;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface JobPostMapper {

    @Mapping(target = "companyId",        source = "company.id")
    @Mapping(target = "companyName",      source = "company.name")
    @Mapping(target = "applicationCount", expression = "java(jobPost.getApplications() != null ? jobPost.getApplications().size() : 0)")
    JobPostResponse toResponse(JobPost jobPost);

    List<JobPostResponse> toResponseList(List<JobPost> jobPosts);

    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "company",      ignore = true)
    @Mapping(target = "applications", ignore = true)
    @Mapping(target = "active",       constant = "true")
    @Mapping(target = "createdAt",    ignore = true)
    @Mapping(target = "updatedAt",    ignore = true)
    @Mapping(target = "createdBy",    ignore = true)
    JobPost toEntity(JobPostRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "company",      ignore = true)
    @Mapping(target = "applications", ignore = true)
    @Mapping(target = "createdAt",    ignore = true)
    @Mapping(target = "updatedAt",    ignore = true)
    @Mapping(target = "createdBy",    ignore = true)
    void updateFromRequest(JobPostRequest request, @MappingTarget JobPost jobPost);
}
