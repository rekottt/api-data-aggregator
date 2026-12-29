package org.example.source;

import org.example.model.DataWrapper;
import java.io.IOException;


public interface ApiSource {
    String getId();
    String getDisplayName();
    DataWrapper<?> fetch() throws IOException;
}
