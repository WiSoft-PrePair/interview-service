package io.wisoft.prepair.interview.external.member;

import io.wisoft.prepair.interview.external.member.dto.MemberProfile;
import io.wisoft.prepair.interview.external.member.dto.MembersData;
import io.wisoft.prepair.interview.external.member.dto.MemberServiceResponse;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;

import java.util.Map;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
@RequiredArgsConstructor
public class MemberServiceClient {

    private final RestClient restClient;

    @Value("${external.member-service.url}")
    private String memberServiceUrl;

    @Value("${external.member-service.api-key}")
    private String apiKey;

    public List<MemberProfile> getMembers() {
        try {
            String url = memberServiceUrl + "/api/members/all";

            MemberServiceResponse<MembersData> response = restClient.get()
                    .uri(url)
                    .header("x-api-prepair", apiKey)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });

            if (response == null || response.data() == null || response.data().members() == null) {
                throw new BusinessException(ErrorCode.MEMBER_SERVICE_ERROR);
            }

            return response.data().members();

        } catch (BusinessException e) {
            throw e;

        } catch (HttpServerErrorException e) {
            throw new BusinessException(ErrorCode.MEMBER_SERVICE_ERROR, e);
        } catch (ResourceAccessException e) {
            throw new BusinessException(ErrorCode.MEMBER_SERVICE_UNAVAILABLE, e);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, e);
        }
    }

    public void sendScore(final UUID memberId, final Integer score) {
        try {
            String url = memberServiceUrl + "/api/members/reward";

            restClient.patch()
                    .uri(url)
                    .header("x-api-prepair", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("memberId", memberId, "score", score))
                    .retrieve()
                    .toBodilessEntity();

        } catch (HttpServerErrorException e) {
            throw new BusinessException(ErrorCode.MEMBER_SERVICE_ERROR, e);
        } catch (ResourceAccessException e) {
            throw new BusinessException(ErrorCode.MEMBER_SERVICE_UNAVAILABLE, e);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, e);
        }
    }

    public MemberProfile getMember(UUID memberId) {
        try {
            String url = memberServiceUrl + "/api/members/" + memberId;

            MemberServiceResponse<MemberProfile> response = restClient.get()
                    .uri(url)
                    .header("x-api-prepair", apiKey)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });

            if (response == null || response.data() == null) {
                throw new BusinessException(ErrorCode.MEMBER_SERVICE_ERROR);
            }

            return response.data();

        } catch (BusinessException e) {
            throw e;

        } catch (HttpServerErrorException e) {
            throw new BusinessException(ErrorCode.MEMBER_SERVICE_ERROR, e);
        } catch (ResourceAccessException e) {
            throw new BusinessException(ErrorCode.MEMBER_SERVICE_UNAVAILABLE, e);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, e);
        }
    }
}
