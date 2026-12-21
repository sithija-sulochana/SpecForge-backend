package com.specforge.ai.dev;



import com.specforge.ai.agents.writer.dto.SrsSection;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.enums.SrsSectionType;
import com.specforge.ai.enums.WorkflowStatus;
import com.specforge.ai.orchestration.state.WorkflowState;

import java.util.List;

public class DemoWorkflowFactory {

    public static WorkflowState create() {

        WorkflowState state = new WorkflowState("demo");

        state.setProjectName("University Tutoring Platform");

        List<SrsSection> sections = createSections();

        SrsWriterResult writerResult = new SrsWriterResult(
                "University Tutoring Platform",
                "1.0-draft",
                sections
        );

        state.setWriterResult(writerResult);

        state.setStatus(WorkflowStatus.SRS_REVIEWED);

        return state;
    }

    private static List<SrsSection> createSections() {

        return List.of(

                new SrsSection(
                        1,
                        SrsSectionType.INTRODUCTION,
                        "Introduction",
                        """
                        ## Purpose

                        The system allows university students
                        to book tutoring sessions with mentors.
                        """,
                        List.of()
                ),

                new SrsSection(
                        2,
                        SrsSectionType.OVERALL_DESCRIPTION,
                        "Overall Description",
                        """
                        ## Actors

                        - Student
                        - Mentor
                        - Administrator
                        """,
                        List.of()
                ),

                new SrsSection(
                        3,
                        SrsSectionType.FUNCTIONAL_REQUIREMENTS,
                        "Functional Requirements",
                        """
                        | ID | Requirement | Priority |
                        |---|---|---|
                        | REQ-001 | Book sessions | HIGH |
                        | REQ-002 | Manage availability | MEDIUM |
                        | REQ-003 | Manage users | HIGH |
                        """,
                        List.of("REQ-001", "REQ-002", "REQ-003")
                )
        );
    }
}