package com.dreamstartlabs.integration_service.config;

import com.dreamstartlabs.integration_service.worker.*;
import io.camunda.client.CamundaClient;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

/**
 * @author Heshan Karunaratne
 */
@Component
public class WorkerStarterConfig {

    private final CamundaClient camundaClient;
    private final LeadGenerationWorker leadGenerationWorker;
    private final NotifyTaskAssignedWorker notifyTaskAssignedWorker;
    private final NotifyVisitStartedWorker notifyVisitStartedWorker;
    private final SyncTaskAndVisitInformationWorker syncTaskAndVisitInformationWorker;
    private final LoanApprovedWorker loanApprovedWorker;
    private final LoanRejectedWorker loanRejectedWorker;

    public WorkerStarterConfig(CamundaClient camundaClient, LeadGenerationWorker leadGenerationWorker, NotifyTaskAssignedWorker notifyTaskAssignedWorker, NotifyVisitStartedWorker notifyVisitStartedWorker, SyncTaskAndVisitInformationWorker syncTaskAndVisitInformationWorker, LoanApprovedWorker loanApprovedWorker, LoanRejectedWorker loanRejectedWorker) {
        this.camundaClient = camundaClient;

        this.leadGenerationWorker = leadGenerationWorker;
        this.notifyTaskAssignedWorker = notifyTaskAssignedWorker;
        this.notifyVisitStartedWorker = notifyVisitStartedWorker;
        this.syncTaskAndVisitInformationWorker = syncTaskAndVisitInformationWorker;
        this.loanApprovedWorker = loanApprovedWorker;
        this.loanRejectedWorker = loanRejectedWorker;
    }

    @PostConstruct
    public void startWorker() {
        camundaClient.newWorker().jobType("lead_generation").handler(leadGenerationWorker).open();
        camundaClient.newWorker().jobType("notify_task_assigned").handler(notifyTaskAssignedWorker).open();
        camundaClient.newWorker().jobType("notify_visit_started").handler(notifyVisitStartedWorker).open();
        camundaClient.newWorker().jobType("sync_task_and_visit_information").handler(syncTaskAndVisitInformationWorker).open();
        camundaClient.newWorker().jobType("loan_approved").handler(loanApprovedWorker).open();
        camundaClient.newWorker().jobType("loan_rejected").handler(loanRejectedWorker).open();
    }

}
