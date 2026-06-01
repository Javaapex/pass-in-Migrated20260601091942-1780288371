package rocketseat.com.passin.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rocketseat.com.passin.domain.attendee.Attendee;
import rocketseat.com.passin.domain.checkin.CheckIn;
import rocketseat.com.passin.domain.checkin.exceptions.CheckInAlreadyExistsException;
import rocketseat.com.passin.repositories.CheckinRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckInServiceTest {

    @Mock
    private CheckinRepository checkinRepository;

    @InjectMocks
    private CheckInService checkInService;

    private Attendee attendee;

    @BeforeEach
    void setUp() {
        attendee = new Attendee();
        attendee.setId("attendee-123");
        attendee.setName("John Doe");
        attendee.setEmail("john.doe@example.com");
    }

    @Test
    void registerCheckIn_shouldSaveNewCheckIn_whenAttendeeHasNotCheckedIn() {
        when(checkinRepository.findByAttendeeId("attendee-123")).thenReturn(Optional.empty());

        checkInService.registerCheckIn(attendee);

        ArgumentCaptor<CheckIn> checkInCaptor = ArgumentCaptor.forClass(CheckIn.class);
        verify(checkinRepository, times(1)).save(checkInCaptor.capture());

        CheckIn savedCheckIn = checkInCaptor.getValue();
        assertNotNull(savedCheckIn);
        assertEquals(attendee, savedCheckIn.getAttendee());
        assertNotNull(savedCheckIn.getCreatedAt());
    }

    @Test
    void registerCheckIn_shouldSetCreatedAtToCurrentTime_whenSavingCheckIn() {
        when(checkinRepository.findByAttendeeId("attendee-123")).thenReturn(Optional.empty());

        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        checkInService.registerCheckIn(attendee);
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        ArgumentCaptor<CheckIn> checkInCaptor = ArgumentCaptor.forClass(CheckIn.class);
        verify(checkinRepository).save(checkInCaptor.capture());

        LocalDateTime createdAt = checkInCaptor.getValue().getCreatedAt();
        assertNotNull(createdAt);
        assertTrue(createdAt.isAfter(before) && createdAt.isBefore(after),
                "createdAt should be close to the current time");
    }

    @Test
    void registerCheckIn_shouldThrowCheckInAlreadyExistsException_whenAttendeeAlreadyCheckedIn() {
        CheckIn existingCheckIn = new CheckIn();
        existingCheckIn.setAttendee(attendee);
        existingCheckIn.setCreatedAt(LocalDateTime.now());

        when(checkinRepository.findByAttendeeId("attendee-123")).thenReturn(Optional.of(existingCheckIn));

        CheckInAlreadyExistsException exception = assertThrows(
                CheckInAlreadyExistsException.class,
                () -> checkInService.registerCheckIn(attendee)
        );

        assertEquals("Attendee already checked in", exception.getMessage());
        verify(checkinRepository, never()).save(any());
    }

    @Test
    void registerCheckIn_shouldNotSave_whenCheckInAlreadyExistsExceptionIsThrown() {
        CheckIn existingCheckIn = new CheckIn();
        existingCheckIn.setAttendee(attendee);

        when(checkinRepository.findByAttendeeId("attendee-123")).thenReturn(Optional.of(existingCheckIn));

        assertThrows(CheckInAlreadyExistsException.class, () -> checkInService.registerCheckIn(attendee));

        verify(checkinRepository, times(0)).save(any(CheckIn.class));
    }

    @Test
    void getCheckIn_shouldReturnPresentOptional_whenCheckInExists() {
        CheckIn existingCheckIn = new CheckIn();
        existingCheckIn.setAttendee(attendee);
        existingCheckIn.setCreatedAt(LocalDateTime.now());

        when(checkinRepository.findByAttendeeId("attendee-123")).thenReturn(Optional.of(existingCheckIn));

        Optional<CheckIn> result = checkInService.getCheckIn("attendee-123");

        assertTrue(result.isPresent());
        assertEquals(existingCheckIn, result.get());
        assertEquals(attendee, result.get().getAttendee());
    }

    @Test
    void getCheckIn_shouldReturnEmptyOptional_whenCheckInDoesNotExist() {
        when(checkinRepository.findByAttendeeId("attendee-999")).thenReturn(Optional.empty());

        Optional<CheckIn> result = checkInService.getCheckIn("attendee-999");

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    void getCheckIn_shouldCallRepositoryWithCorrectAttendeeId() {
        when(checkinRepository.findByAttendeeId(eq("attendee-123"))).thenReturn(Optional.empty());

        checkInService.getCheckIn("attendee-123");

        verify(checkinRepository, times(1)).findByAttendeeId("attendee-123");
    }

    @Test
    void