package org.example.service;

import org.example.io.DataWriter;
import org.example.model.DataWrapper;
import org.example.source.ApiSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AggregatorServiceTest {

    @Mock
    private DataWriter dataWriter;

    @Mock
    private ApiSource sourceA;

    @Mock
    private ApiSource sourceB;


    @Test
    void fetchAndSave_savesEachSourceToJsonWhenFormatIsOne() throws IOException {
        when(sourceA.getDisplayName()).thenReturn("A");
        when(sourceB.getDisplayName()).thenReturn("B");
        DataWrapper<?> wrapperA = new DataWrapper<>("A", "dataA");
        DataWrapper<?> wrapperB = new DataWrapper<>("B", "dataB");
        doReturn(wrapperA).when(sourceA).fetch();
        doReturn(wrapperB).when(sourceB).fetch();

        AggregatorService service = new AggregatorService(dataWriter);
        service.fetchAndSave(List.of(sourceA, sourceB), AggregatorService.FORMAT_JSON, false);

        verify(dataWriter).saveToJson(wrapperA, "output.json", false);
        verify(dataWriter).saveToJson(wrapperB, "output.json", true);
        verify(dataWriter, never()).saveToCsv(any(), anyString(), anyBoolean());
    }

    @Test
    void fetchAndSave_usesCsvWriterWhenFormatIsTwo() throws IOException {
        when(sourceA.getDisplayName()).thenReturn("A");
        DataWrapper<?> wrapperA = new DataWrapper<>("A", "dataA");
        doReturn(wrapperA).when(sourceA).fetch();

        AggregatorService service = new AggregatorService(dataWriter);
        service.fetchAndSave(List.of(sourceA), AggregatorService.FORMAT_CSV, true);

        verify(dataWriter).saveToCsv(wrapperA, "output.csv", true);
    }

    @Test
    void fetchAndSave_continuesWithRemainingSourcesAfterOneFails() throws IOException {
        when(sourceA.getDisplayName()).thenReturn("A");
        when(sourceB.getDisplayName()).thenReturn("B");
        doThrow(new IOException("network down")).when(sourceA).fetch();
        DataWrapper<?> wrapperB = new DataWrapper<>("B", "dataB");
        doReturn(wrapperB).when(sourceB).fetch();

        AggregatorService service = new AggregatorService(dataWriter);
        assertDoesNotThrow(() ->
                service.fetchAndSave(List.of(sourceA, sourceB), AggregatorService.FORMAT_JSON, false));

        // sourceA бросил исключение до вызова writer — сохранена только запись от sourceB
        verify(dataWriter, times(1)).saveToJson(any(), anyString(), anyBoolean());
        verify(dataWriter).saveToJson(eq(wrapperB), eq("output.json"), anyBoolean());
    }

    @Test
    void filenameFor_mapsFormatToExtension() {
        assertEquals("output.json", AggregatorService.filenameFor(AggregatorService.FORMAT_JSON));
        assertEquals("output.csv", AggregatorService.filenameFor(AggregatorService.FORMAT_CSV));
    }
}