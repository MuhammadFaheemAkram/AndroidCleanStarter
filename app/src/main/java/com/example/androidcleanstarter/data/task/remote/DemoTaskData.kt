package com.example.androidcleanstarter.data.task.remote

object DemoTaskData {
    val tasks = listOf(
        TaskDto(
            id = "welcome-task",
            title = "Explore the starter",
            description = "Follow the data flow from the UI to the repository.",
            isCompleted = false,
            createdAt = 1_735_689_600_000L,
        ),
        TaskDto(
            id = "architecture-task",
            title = "Read the architecture notes",
            description = "Learn why each model belongs to a different layer.",
            isCompleted = true,
            createdAt = 1_735_603_200_000L,
        ),
        TaskDto(
            id = "feature-task",
            title = "Build your first feature",
            description = "Use the Tasks feature as a guide for your own screen.",
            isCompleted = false,
            createdAt = 1_735_516_800_000L,
        ),
    )
}
