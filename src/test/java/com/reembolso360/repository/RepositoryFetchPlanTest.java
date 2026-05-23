package com.reembolso360.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.EntityGraph;

class RepositoryFetchPlanTest {

    @Test
    void reimbursementReadsFetchRequesterForDtoMapping() throws NoSuchMethodException {
        assertThat(entityGraph(ReimbursementRequestRepository.class, "findById", UUID.class).attributePaths())
                .contains("requester");
        assertThat(entityGraph(ReimbursementRequestRepository.class, "findAll").attributePaths())
                .contains("requester");
        assertThat(entityGraph(ReimbursementRequestRepository.class, "findByRequesterIdOrderByCreatedAtDesc", UUID.class).attributePaths())
                .contains("requester");
        assertThat(entityGraph(ReimbursementRequestRepository.class, "findAllByOrderByCreatedAtDesc").attributePaths())
                .contains("requester");
    }

    @Test
    void workflowReadsFetchNestedRelationsForAuthorizationAndDtoMapping() throws NoSuchMethodException {
        assertThat(entityGraph(ApprovalHistoryRepository.class, "findByReimbursementRequestIdOrderByCreatedAtDesc", UUID.class).attributePaths())
                .contains("actor");
        assertThat(entityGraph(ReceiptRepository.class, "findById", UUID.class).attributePaths())
                .contains("reimbursementRequest", "reimbursementRequest.requester");
        assertThat(entityGraph(PaymentOrderRepository.class, "findById", UUID.class).attributePaths())
                .contains("reimbursementRequest", "reimbursementRequest.requester");
        assertThat(entityGraph(PaymentOrderRepository.class, "findAll").attributePaths())
                .contains("reimbursementRequest", "reimbursementRequest.requester");
    }

    private EntityGraph entityGraph(Class<?> repositoryType, String methodName, Class<?>... parameterTypes) throws NoSuchMethodException {
        EntityGraph entityGraph = repositoryType.getMethod(methodName, parameterTypes).getAnnotation(EntityGraph.class);
        assertThat(entityGraph)
                .as("%s.%s must declare @EntityGraph", repositoryType.getSimpleName(), methodName)
                .isNotNull();
        return entityGraph;
    }
}
