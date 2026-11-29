package dev.codesoapbox.backity.core.backuptarget.infrastructure.adapters.driving.api.http.controllers;

import dev.codesoapbox.backity.core.backuptarget.application.GetBackupTargetsUseCase;
import dev.codesoapbox.backity.core.backuptarget.domain.BackupTarget;
import dev.codesoapbox.backity.core.backuptarget.domain.TestBackupTarget;
import dev.codesoapbox.backity.testing.http.annotations.ControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ControllerTest
class GetBackupTargetsControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GetBackupTargetsUseCase useCase;

    @Test
    void shouldGetBackupTargets() throws Exception {
        BackupTarget backupTarget = TestBackupTarget.localFolder();
        useCaseReturns(backupTarget);

        var expectedJson = """
                [
                    {
                      "id": "eda52c13-ddf7-406f-97d9-d3ce2cab5a76",
                      "name": "Local folder",
                      "storageConnectionId": "LOCAL_FOLDER_STORAGE_CONNECTION",
                      "pathTemplate": "games/{GAME_PROVIDER_ID}/{GAME_TITLE}/{FILENAME}"
                    }
                ]
                """;
        mockMvc.perform(get("/api/" + BackupTargetsRestResource.RESOURCE_URL))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson));
    }

    private void useCaseReturns(BackupTarget backupTarget) {
        when(useCase.execute())
                .thenReturn(List.of(backupTarget));
    }
}
