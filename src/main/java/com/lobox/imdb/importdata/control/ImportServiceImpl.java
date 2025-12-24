package com.lobox.imdb.importdata.control;

import com.lobox.imdb.person.control.PersonService;
import com.lobox.imdb.person.control.dto.PersonImportDto;
import com.lobox.imdb.title.control.TitleService;
import com.lobox.imdb.title.control.dto.TitleImportDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.zip.GZIPInputStream;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImportServiceImpl implements ImportService {

    private final PersonService personService;
    private final TitleService titleService;

    private static final int BATCH_SIZE = 1_000;

    @Value("${imdb.data.path}")
    private String LOCAL_PATH;

    @Value("${import.max.records}")
    private int maxRecords;

    private int importedRecords = 0;

    @Override
    public void importAll() {
        importData(LOCAL_PATH + "name.basics.tsv.gz", this::importPersons);
        importData(LOCAL_PATH + "title.basics.tsv.gz", this::importTitles);
        importData(LOCAL_PATH + "title.crew.tsv.gz", this::importCrew);
        importData(LOCAL_PATH + "title.principals.tsv.gz", this::importPrincipals);
        importData(LOCAL_PATH + "title.ratings.tsv.gz", this::importRatings);
    }

    private void importData(String source, DataImporter importer) {
        try {
            importer.importData(source);
        } catch (Exception e) {
            log.error("Failed to import data from {}", source, e);
            throw new IllegalStateException("Failed to import data from " + source, e);
        }
    }

    // ================= PERSON =================
    private void importPersons(String source) throws IOException {
        importBatch(source, 4, this::createPersonDto, personService::importPersons);
    }

    // ================= TITLE =================
    private void importTitles(String source) throws IOException {
        importBatch(source, 9, this::createTitleDto, titleService::importTitles);
    }

    // ================= CREW =================
    private void importCrew(String source) throws IOException {
        importBatch(source, 3, this::createCrewDto, titleService::addCrew);
    }

    // ================= ACTORS =================
    private void importPrincipals(String source) throws IOException {
        importBatch(source, 4, this::createPrincipalDto, titleService::addActors);
    }

    // ================= RATINGS =================
    private void importRatings(String source) throws IOException {
        importBatch(source, 3, this::createRatingDto, titleService::addRatings);
    }

    // ================= GENERIC IMPORTER =================
    private <T> void importBatch(String source, int expectedColumns, LineToDtoConverter<T> converter, BatchProcessor<T> batchProcessor) throws IOException {
        List<T> batch = new ArrayList<>(BATCH_SIZE);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(openStream(source)))) {
            reader.readLine();  // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                if (importedRecords >= maxRecords) {
                    log.info("Reached the maximum limit of records: {}", maxRecords);
                    break;
                }

                String[] columns = fastSplit(line, expectedColumns);
                T dto = converter.convert(columns);
                if (dto != null) {
                    batch.add(dto);
                    importedRecords++;
                }


                if (batch.size() >= BATCH_SIZE) {
                    batchProcessor.processBatch(batch);
                    batch.clear();
                }
            }

            if (!batch.isEmpty() && importedRecords < maxRecords) {
                batchProcessor.processBatch(batch);
            }

            importedRecords = 0;
        }
    }

    // ================= DTO CREATION =================
    private PersonImportDto createPersonDto(String[] columns) {
        Integer birth = parseInt(columns[2]);
        Integer death = parseInt(columns[3]);
        Boolean alive = death == null;
        return new PersonImportDto(columns[0], nullIfNA(columns[1]), birth, death, alive);
    }

    private TitleImportDto createTitleDto(String[] columns) {
        return new TitleImportDto(columns[0], nullIfNA(columns[1]), nullIfNA(columns[2]), nullIfNA(columns[3]),
                parseInt(columns[4]), parseInt(columns[5]), parseInt(columns[6]), parseInt(columns[7]), nullIfNA(columns[8]));
    }

    private TitleImportDto createCrewDto(String[] columns) {
        String tconst = columns[0];
        Set<String> directors = splitToSet(columns[1]);
        Set<String> writers = splitToSet(columns[2]);
        return new TitleImportDto(tconst, directors, writers);
    }

    private TitleImportDto createPrincipalDto(String[] columns) {
        String category = columns[3];
        if (!"actor".equals(category) && !"actress".equals(category)) return null;

        String tconst = columns[0];
        String nconst = columns[2];
        return new TitleImportDto(tconst, Set.of(nconst));
    }

    private TitleImportDto createRatingDto(String[] columns) {
        TitleImportDto dto = new TitleImportDto();
        dto.setTconst(columns[0]);
        dto.setAverageRating(parseDouble(columns[1]));
        dto.setNumVotes(parseInt(columns[2]));
        return dto;
    }

    // ================= HELPERS =================
    private InputStream openStream(String source) throws IOException {
        InputStream rawStream = source.startsWith("http") ? new URL(source).openStream() : new FileInputStream(source);
        BufferedInputStream buffered = new BufferedInputStream(rawStream, 4 * 1024 * 1024);
        return source.endsWith(".gz") ? new GZIPInputStream(buffered) : buffered;
    }

    private static String[] fastSplit(String line, int expectedColumns) {
        String[] result = new String[expectedColumns];
        int start = 0;
        int col = 0;

        for (int i = 0; i < line.length() && col < expectedColumns - 1; i++) {
            if (line.charAt(i) == '\t') {
                result[col++] = line.substring(start, i);
                start = i + 1;
            }
        }

        int nextTab = line.indexOf('\t', start);
        if (nextTab == -1) {
            result[col] = line.substring(start);
        } else {
            result[col] = line.substring(start, nextTab);
        }

        for (int i = 0; i < result.length; i++) {
            if (result[i] == null) result[i] = "";
        }

        return result;
    }

    private static Set<String> splitToSet(String value) {
        Set<String> set = new HashSet<>();
        if (value == null || value.equals("\\N")) return set;
        Collections.addAll(set, value.split(","));
        return set;
    }

    private Integer parseInt(String v) {
        return "\\N".equals(v) ? null : Integer.parseInt(v);
    }

    private String nullIfNA(String v) {
        return "\\N".equals(v) ? null : v;
    }

    private Double parseDouble(String v) {
        return "\\N".equals(v) ? null : Double.parseDouble(v);
    }

    // ================= REPLACEMENT FOR FUNCTIONAL INTERFACES =================
    private interface DataImporter {
        void importData(String source) throws IOException;
    }

    private interface LineToDtoConverter<T> {
        T convert(String[] columns);
    }

    private interface BatchProcessor<T> {
        void processBatch(List<T> batch);
    }
}
