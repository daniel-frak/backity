package dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driving.api.http.controllers;

import dev.codesoapbox.backity.core.storageconnection.application.GetStorageConnectionStatusesUseCase;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionStatus;
import dev.codesoapbox.backity.testing.http.annotations.ControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ControllerTest
class GetStorageConnectionStatusesControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GetStorageConnectionStatusesUseCase useCase;

    @Test
    void shouldGetStorageConnectionStatuses() throws Exception {
        Map<StorageConnectionId, StorageConnectionStatus> statuses = Map.of(
                new StorageConnectionId("LOCAL_FILE_SYSTEM"), StorageConnectionStatus.CONNECTED,
                new StorageConnectionId("S3"), StorageConnectionStatus.NOT_CONNECTED
        );
        statusesExist(statuses);
        var expectedJson = """
                {
                  "statuses": {
                    "LOCAL_FILE_SYSTEM": "CONNECTED",
                    "S3": "NOT_CONNECTED"
                  }
                }
                """;

        mockMvc.perform(get("/api/" + StorageConnectionStatusesRestResource.RESOURCE_URL))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson));
    }

    private void statusesExist(Map<StorageConnectionId, StorageConnectionStatus> statuses) {
        when(useCase.execute())
                .thenReturn(statuses);
    }
}
