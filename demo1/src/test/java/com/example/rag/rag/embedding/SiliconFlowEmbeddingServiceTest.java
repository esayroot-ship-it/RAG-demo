package com.example.rag.rag.embedding;

import com.example.rag.client.SiliconFlowClient;
import com.example.rag.config.RagProperties;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SiliconFlowEmbeddingServiceTest {

    @Test
    void splitsTextsIntoConfiguredBatches() {
        SiliconFlowClient siliconFlowClient = mock(SiliconFlowClient.class);
        RagProperties ragProperties = new RagProperties();
        ragProperties.getSiliconFlow().setBatchSize(64);

        when(siliconFlowClient.embed(anyList())).thenAnswer(invocation -> {
            List<String> batch = invocation.getArgument(0);
            List<List<Double>> embeddings = new ArrayList<>();
            for (String text : batch) {
                embeddings.add(List.of((double) Integer.parseInt(text)));
            }
            return embeddings;
        });

        SiliconFlowEmbeddingService service = new SiliconFlowEmbeddingService(siliconFlowClient, ragProperties);
        List<String> texts = new ArrayList<>();
        for (int index = 0; index < 130; index++) {
            texts.add(String.valueOf(index));
        }

        List<List<Double>> result = service.embedTexts(texts);

        assertThat(result).hasSize(130);
        assertThat(result.getFirst()).containsExactly(0D);
        assertThat(result.get(64)).containsExactly(64D);
        assertThat(result.getLast()).containsExactly(129D);
        verify(siliconFlowClient, times(3)).embed(anyList());
    }

    @Test
    void returnsEmptyListWhenTextsEmpty() {
        SiliconFlowClient siliconFlowClient = mock(SiliconFlowClient.class);
        RagProperties ragProperties = new RagProperties();
        SiliconFlowEmbeddingService service = new SiliconFlowEmbeddingService(siliconFlowClient, ragProperties);

        assertThat(service.embedTexts(List.of())).isEmpty();
        verify(siliconFlowClient, times(0)).embed(anyList());
    }
}
