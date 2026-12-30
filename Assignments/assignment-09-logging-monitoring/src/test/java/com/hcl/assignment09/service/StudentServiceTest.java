package com.hcl.assignment09.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.hcl.assignment09.dto.StudentRequest;
import com.hcl.assignment09.exception.StudentServiceException;
import com.hcl.assignment09.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StudentServiceTest {

    @Test
    void repositoryFailureIsLoggedAtErrorAndWrapped() {
        StudentRepository repository = mock(StudentRepository.class);
        when(repository.save(any())).thenThrow(new IllegalStateException("storage unavailable"));
        StudentService service = new StudentService(repository);

        Logger logger = (Logger) LoggerFactory.getLogger(StudentService.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);

        try {
            StudentServiceException exception = assertThrows(
                    StudentServiceException.class,
                    () -> service.create(new StudentRequest("Test", "test@example.com")));
            assertEquals("Student creation failed", exception.getMessage());
            assertTrue(appender.list.stream()
                    .anyMatch(event -> event.getLevel() == Level.ERROR
                            && event.getFormattedMessage().contains("Failed to create student")));
        } finally {
            logger.detachAppender(appender);
        }
    }
}
