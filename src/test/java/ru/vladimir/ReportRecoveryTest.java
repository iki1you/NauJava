package ru.vladimir;

import java.util.List;

import org.junit.jupiter.api.Test;
import ru.vladimir.model.Report;
import ru.vladimir.model.ReportStatus;
import ru.vladimir.repository.ProjectRepository;
import ru.vladimir.repository.ReportRepository;
import ru.vladimir.repository.UserRepository;
import ru.vladimir.service.ReportServiceImpl;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportRecoveryTest {
    @Test
    void interruptedReportBecomesErrorOnStartup() {
        Report report = new Report();
        ReportRepository repository = mock(ReportRepository.class);
        when(repository.findAllByStatus(ReportStatus.CREATED)).thenReturn(List.of(report));
        ReportServiceImpl service = new ReportServiceImpl(repository, mock(UserRepository.class),
                mock(ProjectRepository.class), mock(JsonMapper.class));
        try {
            service.recoverInterruptedReports();
            assertEquals(ReportStatus.ERROR, report.getStatus());
            assertNull(report.getContent());
            verify(repository).save(report);
        } finally {
            service.stopExecutor();
        }
    }
}
