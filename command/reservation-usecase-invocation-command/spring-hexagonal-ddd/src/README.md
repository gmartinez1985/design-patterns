## Sequence Diagram: Command Bus Workflow
```plantuml
@startuml
sequenceDiagram
title CommandBus startup and execution (human-readable)

    actor Boot as App startup
    actor User as Command request
    participant Bus as CommandBus
    participant UCResolver as UseCaseResolver
    participant Registry as UseCaseRegistry
    participant TypeResolver as CommandTypeResolver

    %% Block 1: Startup / Registration
    rect rgba(200,245,255,0.45)
      Note over Boot,TypeResolver: Startup / Registration
      Boot->>Registry: Register available use cases
      Registry->>TypeResolver: What command type does this use case handle?
      TypeResolver-->>Registry: Associated command type
      Registry->>Registry: Store mapping: command → use case
    end

    %% Block 2: Execution / Dispatch
    rect rgba(235,255,220,0.45)
      Note over User,Registry: Execution / Dispatch
      User->>Bus: Execute this command
      Bus->>UCResolver: Find who handles this command
      UCResolver->>Registry: Do you have a handler for this command type?
      Registry-->>UCResolver: Matching use case
      UCResolver-->>Bus: Return use case
      Bus-->>User: Execution completed (result)
    end
