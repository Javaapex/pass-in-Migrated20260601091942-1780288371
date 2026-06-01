# Test Plan: Pass-In Java Migration Project

---

## 1. Unit Test Inventory

### 1.1 `ExceptionEntityHandler`

| Method | Class Under Test | Assertions |
|---|---|---|
| `handleEventNotFound` | `ExceptionEntityHandler` | Returns `404 NOT FOUND`, body is empty |
| `handleEventFull` | `ExceptionEntityHandler` | Returns `400 BAD REQUEST`, body contains `ErrorResponseDTO` with exception message |
| `handleAttendeeNotFound` | `ExceptionEntityHandler` | Returns `404 NOT FOUND`, body is empty |
| `handleAttendeeAlreadyExists` | `ExceptionEntityHandler` | Returns `409 CONFLICT`, body is empty |
| `handleCheckInAlreadyExists` | `ExceptionEntityHandler` | Returns `409 CONFLICT`, body is empty |

```java
// Example: ExceptionEntityHandlerTest.java
@ExtendWith(MockitoExtension.class)
class ExceptionEntityHandlerTest {

    private ExceptionEntityHandler handler = new ExceptionEntityHandler();

    @Test
    void handleEventNotFound_returns404() {
        ResponseEntity response = handler.handleEventNotFound(new EventNotFoundException("not found"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void handleEventFull_returns400WithBody() {
        ResponseEntity<ErrorResponseDTO> response = handler.handleEventFull(new EventFullException("Event is full"));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Event is full", response.getBody().message());
    }

    @Test
    void handleAttendeeAlreadyExists_returns409() {
        ResponseEntity response = handler.handleAttendeeAlreadyExists(new AttendeeAlreadyExistException("exists"));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void handleCheckInAlreadyExists_returns409() {
        ResponseEntity response = handler.handleCheckInAlreadyExists(new CheckInAlreadyExistsException("exists"));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }
}
```

---

### 1.2 `AttendeeController`

| Method | Assertions |
|---|---|
| `getAttendeeBadge` | Returns `200 OK`, response body is non-null `AttendeeBadgeResponseDTO`, delegates to `AttendeeService` |
| `getAttendeeBadge` (attendee not found) | Propagates `AttendeeNotFoundException`, resolved to `404` via handler |
| `registerCheckIn` | Returns `201 CREATED`, `Location` header matches `/attendees/{attendeeId}/badge` |
| `registerCheckIn` (duplicate) | Propagates `CheckInAlreadyExistsException`, resolved to `409` via handler |

```java
// Example: AttendeeControllerTest.java
@WebMvcTest(AttendeeController.class)
class AttendeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AttendeeService attendeeService;

    @Test
    void getAttendeeBadge_returns200() throws Exception {
        AttendeeBadgeResponseDTO dto = new AttendeeBadgeResponseDTO(...);
        when(attendeeService.getAttendeeBadge(eq("abc123"), any())).thenReturn(dto);

        mockMvc.perform(get("/attendees/abc123/badge"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.name").exists());
    }

    @Test
    void getAttendeeBadge_notFound_returns404() throws Exception {
        when(attendeeService.getAttendeeBadge(eq("missing"), any()))
            .thenThrow(new AttendeeNotFoundException("not found"));

        mockMvc.perform(get("/attendees/missing/badge"))
               .andExpect(status().isNotFound());
    }

    @Test
    void registerCheckIn_returns201WithLocationHeader() throws Exception {
        doNothing().when(attendeeService).checkInAttendee("abc123");

        mockMvc.perform(post("/attendees/abc123/check-in"))
               .andExpect(status().isCreated())
               .andExpect(header().string("Location", containsString("/attendees/abc123/badge")));
    }

    @Test
    void registerCheckIn_duplicate_returns409() throws Exception {
        doThrow(new CheckInAlreadyExistsException("exists"))
            .when(attendeeService).checkInAttendee("abc123");

        mockMvc.perform(post("/attendees/abc123/check-in"))
               .andExpect(status().isConflict());
    }
}
```

---

### 1.3 `AttendeeService` *(inferred)*

| Method | Assertions |
|---|---|
| `getAttendeeBadge` | Returns valid DTO for existing attendee; throws `AttendeeNotFoundException` for unknown ID |
| `checkInAttendee` | Calls `CheckInService`; throws `CheckInAlreadyExistsException` on duplicate; throws `AttendeeNotFoundException` for unknown ID |

---

### 1.4 `PassInApplication`

| Test | Assertion |
|---|---|
| Context loads | `@SpringBootTest` context starts without errors |

```java
@SpringBootTest
class PassInApplicationTest {
    @Test
    void contextLoads() { }
}
```

---

## 2. Automated Test Plan

### 2.1 Integration Tests

> Use `@SpringBootTest(webEnvironment = RANDOM_PORT)` + `TestRestTemplate` or `MockMvc`.

| Test ID | Endpoint | Scenario | Expected Result |
|---|---|---|---|
| INT-01 | `GET /attendees/{id}/badge` | Valid attendee ID | `200 OK`, valid JSON badge |
| INT-