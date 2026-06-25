package com.example.hireflow.mapper;

import com.example.hireflow.dto.response.ApplicationResponse;
import com.example.hireflow.model.Application;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ApplicationMapper {

    @Mapping(target = "candidateId",    source = "candidate.id")
    @Mapping(target = "candidateName",  source = "candidate.name")
    @Mapping(target = "candidateEmail", source = "candidate.email")
    @Mapping(target = "jobId",          source = "jobPost.id")
    @Mapping(target = "jobTitle",       source = "jobPost.title")
    @Mapping(target = "companyName",    source = "jobPost.company.name")
    ApplicationResponse toResponse(Application application);
}
