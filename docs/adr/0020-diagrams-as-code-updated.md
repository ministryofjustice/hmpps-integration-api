# 0002 - Use PlantUML to create diagrams
2026-12-14

## Status

Draft

## Context

We need diagrams to visualise our architecture. We had decided that diagrams as code were the way forward due to
the following reasons:
- Can be stored in source control
- Multiple output formats
- Consistency, everyone will get the same output

ADR 0002 previously recommended a pure plant UML approach 
Research was previously done on the following tools: [Structurizr](https://structurizr.com/) and [PlantUML](https://plantuml.com/)
However there are a wide variety of tools that perform in this area. Including [Mermaid](https://mermaid.js.org/)

## Decision

We had previously decided to use PlantUML for the reasons outlined in ADR 0002. We should not restrict ourselves to tooling that potentially slows us down, and should use tooling appropriate to the use case.

different tools are appropriate for different use cases. [Visual paradigm puts this well](https://blog.visual-paradigm.com/from-mermaid-to-plantuml-a-guide-to-diagram-as-code-workflows/)

- C4 diagrams should use **structurizr** 
    - Only C4 diagrams should use this tool, its what it was made for. 
    - The file structurizr.dsl shall be the source of truth for the C4 context, and generated artifacts.
- When developing diagrams, the original developer should use their judgement as to the type of diagramming as code tool to use
    - Plant UML diagrams are widely useful for a wide variety of complex use cases
    - Mermaid has a simpler sytax than plant UML, and is more appropriate for simpler diagrams
- Generating diagrams as code is always better than generating diagrams using other means

## Consequences

1. Our GitHub repository will contain references to PlantUML and other diagram types, as well as the corresponding diagrams as code to
generate them.
2. Our [API Documentation](https://ministryofjustice.github.io/hmpps-integration-api-docs/) will provide links to diagrams 
hosted in our main repository. these existing diagrams should not be changed without a more compelling reason.
3. When making changes to diagrams as code files. We need to be conscious to check the generated diagrams. 