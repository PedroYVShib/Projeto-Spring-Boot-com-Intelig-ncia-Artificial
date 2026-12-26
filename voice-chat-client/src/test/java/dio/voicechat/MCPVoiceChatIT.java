package dio.voicechat;

import dio.voicechat.infrastructure.http.VoiceChatController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = "spring.ai.openai.api-key=${OPENAI_API_KEY:test-key}")
class MCPVoiceChatIT {

    @Autowired
    ToolCallbackProvider mcpToolProvider;

    @Autowired
    VoiceChatController voiceChatController;

    @Test
    void should_discoverRemoteMcpTools_from_budgetingServer() {
        var toolNames = Arrays.stream(mcpToolProvider.getToolCallbacks())
                .map(cb -> cb.getToolDefinition().name())
                .toList();

        assertThat(toolNames)
            .contains("persist_transaction", "list_transactions_by_category");
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".+")
    void should_transcribeAudio_callMcpTool_and_returnMp3() throws Exception {
        var audioResource = new ClassPathResource("audio/recording-1.m4a");
        var multipartFile = new MockMultipartFile(
                "file",
                "recording-1.m4a",
                "audio/mp4",
                audioResource.getInputStream()
        );

        var response = voiceChatController.transcribe(multipartFile);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().contentLength()).isGreaterThan(0);
    }
}