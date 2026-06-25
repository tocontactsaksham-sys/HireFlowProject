package com.example.hireflow.repository;

import com.example.hireflow.model.JobPost;
import org.springframework.data.jpa.domain.Specification;

public class JobPostSpecification {

    // Only show active listings
    public static Specification<JobPost> isActive() {
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    // Case-insensitive partial match on title
    public static Specification<JobPost> hasTitle(String title) {
        return (root, query, cb) ->
            (title == null || title.isBlank()) ? null
            : cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
    }

    // Case-insensitive partial match on location
    public static Specification<JobPost> hasLocation(String location) {
        return (root, query, cb) ->
            (location == null || location.isBlank()) ? null
            : cb.like(cb.lower(root.get("location")), "%" + location.toLowerCase() + "%");
    }

    // maxSalary of the post must be >= the user's minimum expectation
    public static Specification<JobPost> maxSalaryAtLeast(Double minSalary) {
        return (root, query, cb) ->
            minSalary == null ? null
            : cb.greaterThanOrEqualTo(root.get("maxSalary"), minSalary);
    }

    // minSalary of the post must be <= the user's maximum budget
    public static Specification<JobPost> minSalaryAtMost(Double maxSalary) {
        return (root, query, cb) ->
            maxSalary == null ? null
            : cb.lessThanOrEqualTo(root.get("minSalary"), maxSalary);
    }
}
