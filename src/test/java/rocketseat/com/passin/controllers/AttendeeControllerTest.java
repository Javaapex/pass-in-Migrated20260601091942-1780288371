package rocketseat.com.passin.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;
import rocketseat.com.passin.dto.attendee.AttendeeBadgeResponseDTO;
import rocketseat.com.passin.services.AttendeeService;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendeeControllerTest {

    @Mock
    private AttendeeService attendeeService;

    @InjectMocks
    private AttendeeController attendeeController;

    private UriComponentsBuilder uriComponentsBuilder;

    @BeforeEach
    void setUp() {
        uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl("http://localhost:8080");
    }

    @Test
    void getAttendeeBadge_shouldReturnOkWithBadgeResponse() {
        String attendeeId = "attendee-123";
        AttendeeBadgeResponseDTO mockResponse = mock(AttendeeBadgeResponseDTO.class);

        when(attendeeService.getAttendeeBadge(eq(attendeeId), any(UriComponentsBuilder.class)))
                .thenReturn(mockResponse);

        ResponseEntity<AttendeeBadgeResponseDTO> result = attendeeController.getAttendeeBadge(attendeeId, uriComponentsBuilder);

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(mockResponse, result.getBody());
    }

    @Test
    void getAttendeeBadge_shouldCallAttendeeServiceWithCorrectAttendeeId() {
        String attendeeId = "attendee-456";
        AttendeeBadgeResponseDTO mockResponse = mock(AttendeeBadgeResponseDTO.class);

        when(attendeeService.getAttendeeBadge(eq(attendeeId), any(UriComponentsBuilder.class)))
                .thenReturn(mockResponse);

        attendeeController.getAttendeeBadge(attendeeId, uriComponentsBuilder);

        verify(attendeeService, times(1)).getAttendeeBadge(eq(attendeeId), any(UriComponentsBuilder.class));
    }

    @Test
    void getAttendeeBadge_shouldReturnResponseWithBodyFromService() {
        String attendeeId = "attendee-789";
        AttendeeBadgeResponseDTO mockResponse = mock(AttendeeBadgeResponseDTO.class);

        when(attendeeService.getAttendeeBadge(eq(attendeeId), any(UriComponentsBuilder.class)))
                .thenReturn(mockResponse);

        ResponseEntity<AttendeeBadgeResponseDTO> result = attendeeController.getAttendeeBadge(attendeeId, uriComponentsBuilder);

        assertSame(mockResponse, result.getBody());
        assertEquals(200, result.getStatusCode().value());
    }

    @Test
    void getAttendeeBadge_shouldPropagateExceptionFromService() {
        String attendeeId = "invalid-attendee";

        when(attendeeService.getAttendeeBadge(eq(attendeeId), any(UriComponentsBuilder.class)))
                .thenThrow(new RuntimeException("Attendee not found"));

        assertThrows(RuntimeException.class, () ->
                attendeeController.getAttendeeBadge(attendeeId, uriComponentsBuilder)
        );
    }

    @Test
    void registerCheckIn_shouldReturnCreatedStatus() {
        String attendeeId = "attendee-123";
        doNothing().when(attendeeService).checkInAttendee(attendeeId);

        ResponseEntity result = attendeeController.registerCheckIn(attendeeId, uriComponentsBuilder);

        assertNotNull(result);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
    }

    @Test
    void registerCheckIn_shouldReturnLocationHeaderWithCorrectUri() {
        String attendeeId = "attendee-123";
        doNothing().when(attendeeService).checkInAttendee(attendeeId);

        ResponseEntity result = attendeeController.registerCheckIn(attendeeId, uriComponentsBuilder);

        URI location = result.getHeaders().getLocation();
        assertNotNull(location);
        assertTrue(location.toString().contains(attendeeId));
        assertTrue(location.toString().contains("/attendees/" + attendeeId + "/badge"));
    }

    @Test
    void registerCheckIn_shouldCallCheckInAttendeeWithCorrectId() {
        String attendeeId = "attendee-456";
        doNothing().when(attendeeService).checkInAttendee(attendeeId);

        attendeeController.registerCheckIn(attendeeId, uriComponentsBuilder);

        verify(attendeeService, times(1)).checkInAttendee(attendeeId);
    }

    @Test
    void registerCheckIn_shouldReturnEmptyBody() {
        String attendeeId = "attendee-789";
        doNothing().when(attendeeService).checkInAttendee(attendeeId);

        ResponseEntity result = attendeeController.registerCheckIn(attendeeId, uriComponentsBuilder);

        assertNull(result.getBody());
    }

    @Test
    void registerCheckIn_shouldPropagateExceptionFromService() {
        String attendeeId = "already-checked-in";

        doThrow(new RuntimeException("Already