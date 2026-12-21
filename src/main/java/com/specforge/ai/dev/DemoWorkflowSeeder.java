package com.specforge.ai.dev;



import com.specforge.ai.repository.WorkflowRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class DemoWorkflowSeeder implements CommandLineRunner {

    private final WorkflowRepository workflowRepository;

    public DemoWorkflowSeeder(
            WorkflowRepository workflowRepository
    ) {
        this.workflowRepository = workflowRepository;
    }

    @Override
    public void run(String... args) {

        var state = DemoWorkflowFactory.create();

        workflowRepository.save(state);

        System.out.println(
                "Demo workflow initialized: " + state.getWorkflowId()
        );
    }
}