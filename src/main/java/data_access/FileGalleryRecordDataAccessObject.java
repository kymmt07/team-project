package data_access;

import entity.GalleryRecord;
import use_case.gallery.GalleryRecordDataAccessInterface;

import java.io.*;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Stores each player's recent harvested flowers in a local CSV file.
 */
public class FileGalleryRecordDataAccessObject implements GalleryRecordDataAccessInterface {

    private static final String HEADER = "username, flowers";

    private final File csvFile;
    private final Map<String, GalleryRecord> records = new LinkedHashMap<>();

    public FileGalleryRecordDataAccessObject(String csvPath) {
        csvFile = new File(csvPath);
        if (csvFile.length() == 0) {
            writeFile();
        } else {
            readFile();
        }
    }

    @Override
    public GalleryRecord get(String username) {
        return records.get(username);
    }

    @Override
    public void save(GalleryRecord record) {
        records.put(record.getUsername(), record);
        writeFile();
    }

    private void readFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
            final String header = reader.readLine();

            if (!HEADER.equals(header)) {
                throw new IllegalArgumentException("Invalid gallery CSV header.");
            }

            String row;
            while ((row = reader.readLine()) != null) {
                if (row.isEmpty()) {
                    continue;
                }

                final String[] col = row.split(",", -1);

                if (col.length != 2) {
                    throw new IllegalArgumentException("Invalid gallery row:" + row);
                }

                final String username = URLDecoder.decode(col[0], StandardCharsets.UTF_8);

                final GalleryRecord record = new GalleryRecord(username);

                if (!col[1].isEmpty()) {
                    for (String variant : col[1].split(",", -1)) {
                        record.addFlower(Integer.parseInt(variant));
                    }
                }

                records.put(username, record);
            }
        } catch (IOException | IllegalArgumentException ex) {
            throw new RuntimeException("Could not read gallery records.", ex);
        }
    }

    private void writeFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile))) {
            writer.write(HEADER);
            writer.newLine();

            for (GalleryRecord record : records. values()) {
                final StringJoiner flowers = new StringJoiner(";");

                for (int variant : record.getFlowers()) {
                    flowers.add(String.valueOf(variant));
                }

                final String username = URLEncoder.encode(record.getUsername(), StandardCharsets.UTF_8);

                writer.write(username + "," + flowers);
                writer.newLine();
            }
        } catch (IOException ex) {
            throw new RuntimeException("Could not save gallery records.", ex);
        }
    }
}
