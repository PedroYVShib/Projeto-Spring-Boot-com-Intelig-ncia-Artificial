package dio.voicechat.infrastructure.http;

import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.ObjectProvider;

import java.io.IOException;
import java.nio.charset.Charset;

@RestController
@RequestMapping("/transactions")
public class VoiceChatController {

    private final TranscriptionModel transcriptionModel;
    private final ChatClient chatClient;
    private final TextToSpeechModel textToSpeechModel;

    public VoiceChatController(TranscriptionModel transcriptionModel,
                               @Value("classpath:prompts/system-message.st") Resource systemPrompt,
                               ChatClient.Builder chatClientBuilder,
                               ObjectProvider<ToolCallbackProvider> mcpToolProvider,
                               TextToSpeechModel textToSpeechModel) throws IOException {
        this.transcriptionModel = transcriptionModel;
        var builder = chatClientBuilder
                .defaultSystem(systemPrompt.getContentAsString(Charset.defaultCharset()));
        mcpToolProvider.ifAvailable(builder::defaultToolCallbacks);
        this.chatClient = builder.build();
        this.textToSpeechModel = textToSpeechModel;
    }

    @PostMapping(value = "/ai", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mp3")
    public ResponseEntity<Resource> transcribe(@RequestParam("file") MultipartFile file) {
        var userMessage = transcriptionModel.transcribe(file.getResource());
        var result = chatClient.prompt().user(userMessage).call().content();

        byte[] audio = textToSpeechModel.call(result);
        var resource = new ByteArrayResource(audio);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename("audio.mp3")
                                .build()
                                .toString())
                .body(resource);
    }
}