package com.yoao.boot.demo;

import com.yoao.boot.common.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("dev")
@RestController
@RequestMapping("/api/demo/notes")
public class DatabaseDemoController {

    private static final RowMapper<Note> NOTE_MAPPER =
        (row, number) -> new Note(row.getLong("id"), row.getString("content"));

    private final JdbcTemplate jdbcTemplate;

    public DatabaseDemoController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public ApiResponse<List<Note>> list() {
        return ApiResponse.ok(jdbcTemplate.query(
            "SELECT id, content FROM demo_note ORDER BY id DESC LIMIT 20", NOTE_MAPPER));
    }

    @PostMapping
    public ApiResponse<Note> create(@Valid @RequestBody CreateNote request) {
        return ApiResponse.ok(jdbcTemplate.queryForObject(
            "INSERT INTO demo_note (content) VALUES (?) RETURNING id, content",
            NOTE_MAPPER, request.content()));
    }

    public record Note(long id, String content) {
    }

    public record CreateNote(@NotBlank @Size(max = 200) String content) {
    }
}
