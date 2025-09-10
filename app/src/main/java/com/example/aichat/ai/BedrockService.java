package com.example.aichat.ai;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockagentruntime.BedrockAgentRuntimeClient;
import software.amazon.awssdk.services.bedrockagentruntime.model.RetrieveAndGenerateRequest;
import software.amazon.awssdk.services.bedrockagentruntime.model.RetrieveAndGenerateResponse;

@Service
public class BedrockService {

    @Value("${aws.accessKeyId}")
    private String accessKey;

    @Value("${aws.secretKey}")
    private String secretKey;

    @Value("${aws.region}")
    private String region;

    @Value("${bedrock.knowledgeBaseId}")
    private String knowledgeBaseId;

    @Value("${bedrock.modelId}")
    private String modelId;

    private BedrockAgentRuntimeClient client;

    @PostConstruct
    public void init() {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
        this.client = BedrockAgentRuntimeClient.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build();
    }

    public BedrockResponse retrieveAndGenerate(String inputText, String sessionId) {
        RetrieveAndGenerateRequest.Builder requestBuilder = RetrieveAndGenerateRequest.builder()
                .input(builder -> builder.text(inputText).build())
                .retrieveAndGenerateConfiguration(builder -> builder
                        .type("KNOWLEDGE_BASE")
                        .knowledgeBaseConfiguration(kb -> kb
                                .knowledgeBaseId(knowledgeBaseId)
                                .modelArn("arn:aws:bedrock:" + region + "::foundation-model/" + modelId)
                        )
                );

        if (sessionId != null && !sessionId.isBlank()) {
            requestBuilder.sessionId(sessionId);
        }

        try {
            RetrieveAndGenerateResponse response = client.retrieveAndGenerate(requestBuilder.build());
            return new BedrockResponse(response.output().text(), response.sessionId());
        } catch (Exception e) {
            e.printStackTrace();
            return new BedrockResponse("Error: Could not get a response from Bedrock. Please check the logs.", null);
        }
    }
}
