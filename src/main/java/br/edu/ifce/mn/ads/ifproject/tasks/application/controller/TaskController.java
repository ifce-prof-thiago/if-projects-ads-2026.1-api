package br.edu.ifce.mn.ads.ifproject.tasks.application.controller;

import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.TaskRequest;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.TaskResponse;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.CalendarTaskResponse;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.WeeklyActivityDetailsResponse;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.WeeklyActivitiesResponse;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.WeeklyActivityResponse;
import br.edu.ifce.mn.ads.ifproject.tasks.application.services.TaskService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/v1")
public class TaskController {

    public record MoveTaskRequest(UUID taskGroupId, String status) {}

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @PostMapping("/task")
    public ResponseEntity<TaskResponse> create(@RequestBody TaskRequest request) {
        var task = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new TaskResponse(task));
    }

    // ESSA É A ROTA QUE ESTAVA FALTANDO (O CULPADO PELO ERRO 404 NO F5)
    @GetMapping("/projects/{projectId}/task")
    public ResponseEntity<List<TaskResponse>> findByProject(@PathVariable UUID projectId) {
        var tasks = service.findByProject(projectId);
        var response = tasks.stream().map(TaskResponse::new).collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/task/{id}")
    public ResponseEntity<TaskResponse> update(@PathVariable UUID id, @RequestBody TaskRequest request) {
        var task = service.update(id, request);
        return ResponseEntity.ok(new TaskResponse(task));
    }

    @DeleteMapping("/task/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping({"/task/{id}/archive", "/task/{id}/archived"})
    public ResponseEntity<Void> archive(@PathVariable UUID id) {
        service.archive(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/task/{id}/activate")
    public ResponseEntity<Void> activate(@PathVariable UUID id) {
        service.activate(id);
        return ResponseEntity.noContent().build();
    }

     @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
        // Retorna o código 400 com a mensagem de erro que o TaskService gerou
        return ResponseEntity.badRequest().body(ex.getMessage());
    }


     @GetMapping("/dashboard/weekly-activity")
    public ResponseEntity<List<WeeklyActivityResponse>> getWeeklyActivity() {
        return ResponseEntity.ok(service.getWeeklyActivity());
    }

    @GetMapping("/dashboard/weekly-activities")
    public ResponseEntity<List<WeeklyActivitiesResponse>> getWeeklyActivities() {
        return ResponseEntity.ok(service.getWeeklyActivities());
    }

    @GetMapping("/dashboard/weekly-activities/{date}")
    public ResponseEntity<WeeklyActivityDetailsResponse> getWeeklyActivityDetails(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(service.getWeeklyActivityDetails(date));
    }

    @GetMapping("/dashboard/calendar")
    public ResponseEntity<List<CalendarTaskResponse>> getCalendarTasks() {
        return ResponseEntity.ok(service.getCalendarTasks());
    }

       @PatchMapping("/task/{id}/move")
    public ResponseEntity<Void> move(@PathVariable UUID id, @RequestBody MoveTaskRequest request) {
        service.move(id, request.taskGroupId(), request.status());
        return ResponseEntity.noContent().build();

    }

        @GetMapping("/dashboard/stats")
    public ResponseEntity<br.edu.ifce.mn.ads.ifproject.tasks.application.dto.DashboardStatsResponse> getDashboardStats() {
        return ResponseEntity.ok(service.getDashboardStats());
    }

    
}