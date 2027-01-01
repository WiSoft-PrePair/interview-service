package io.wisoft.prepair.interview.question.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Job {

    BACKEND("백엔드 개발자"),
    FRONTEND("프론트엔드 개발자"),
    FULLSTACK("풀스택 개발자"),
    AI_ML("AI/ML 엔지니어"),
    DEVOPS("DevOps 엔지니어"),
    SECURITY("보안 엔지니어");

    private final String title;
}