package benchmark;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class CSVWriter implements AutoCloseable {
    private static final String HEADER =
            "num_rep,algorithm,version,data_type,array_size,input_pattern,granularity,threads,execution_time_ns,seed";

    private final BufferedWriter writer;

    public CSVWriter(String filename) throws IOException{
        File file = new File(filename);
        boolean fileExists = file.exists();

        writer = new BufferedWriter(new FileWriter(file, true));

        if(!fileExists || file.length() == 0) {
            writer.write(HEADER);
            writer.newLine();
        }
    }

    public void writeResult(
            int num_rep,
            String algorithm,
            String version,
            String dataType,
            int arraySize,
            String inputPattern,
            int granularity,
            int threads,
            long executionTime,
            long seed
    ) throws IOException{
        String line = String.join(",",
                String.valueOf(num_rep),
                algorithm,
                version,
                dataType,
                String.valueOf(arraySize),
                inputPattern,
                String.valueOf(granularity),
                String.valueOf(threads),
                String.valueOf(executionTime),
                String.valueOf(seed)
        );

        writer.write(line);
        writer.newLine();
    }

    public void close() throws IOException{
        writer.close();
    }
}
