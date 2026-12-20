package file;

import datastructures.IdHashTable;
import datastructures.SuspectList;
import model.Suspect;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class FileLoader {
    private int totalRecords, validRecords, invalidRecords, duplicateRecords;
    private StringBuilder errorDetails = new StringBuilder();

    //reset statistics before load new database
    private void resetStatistics() {
        totalRecords = 0;
        validRecords = 0;
        invalidRecords = 0;
        duplicateRecords = 0;
        errorDetails.setLength(0);
    }

    //load the crime scene DNA from file
    public String loadCrimeScene(File file) throws IOException {
        StringBuilder dna = new StringBuilder();
        //read line by line
        try (BufferedReader reader = Files.newBufferedReader(file.toPath())) {
            String line;

            while ((line = reader.readLine()) != null) {
                dna.append(line.trim());
            }
        }
        String sequence = DNAValidator.normalizeDNA(dna.toString());

        //check empty
        if (sequence.isEmpty()) {
            throw new IllegalArgumentException("Empty DNA file.");
        }

        //check invalid char
        int position = DNAValidator.findInvalidPosition(sequence);
        if (position != -1) {
            throw new IllegalArgumentException("Invalid character '" + sequence.charAt(position) + "' at position " + (position + 1));
        }

        return sequence;
    }

    //check if the first line is header for csv files
    private boolean isHeader(String line) {
        String header = line.trim().toLowerCase().replace(" ", "").replace("\t", "");

        return header.equals("id,dna")
                || header.equals("suspectid,dnasequence")
                || header.equals("iddna")
                || header.equals("suspectiddnasequence");
    }

    private Suspect parseLine(String line) {
        line = line.trim();

        int separator = line.indexOf(',');

        //check txt format
        if (separator == -1) {
            for (int i = 0; i < line.length(); i++) {
                if (Character.isWhitespace(line.charAt(i))) {
                    separator = i;
                    break;
                }
            }
        }

        //missing ID or DNA
        if (separator <= 0 || separator == line.length() - 1) {
            return null;
        }

        //extract id & dna
        String id = line.substring(0, separator).trim();
        String dna = DNAValidator.normalizeDNA(line.substring(separator + 1));

        //validate it
        if (!DNAValidator.isValidId(id) || !DNAValidator.isValidDNA(dna)) {
            return null;
        }

        return new Suspect(id, dna);
    }


    public SuspectList loadSuspects(File file) throws IOException {
        resetStatistics();

        SuspectList suspects = new SuspectList();
        IdHashTable ids = new IdHashTable();

        int lineNumber = 0;
        boolean firstLine = true;

        try (BufferedReader reader = Files.newBufferedReader(file.toPath())) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                //check non-empty line
                if (firstLine) {
                    firstLine = false;
                    if (isHeader(line)) {
                        continue;
                    }
                }
                totalRecords++;

                //extract & validate suspect data
                Suspect suspect = parseLine(line);
                if (suspect == null) {
                    invalidRecords++;
                    errorDetails.append("Line ").append(lineNumber).append(": Invalid data\n");//we use .append twice bcuz it is better than ""+""
                    continue;
                }

                //check dup IDs
                if (!ids.add(suspect.getId())) {
                    duplicateRecords++;
                    errorDetails.append("Line ").append(lineNumber).append(": Duplicate ID - ").append(suspect.getId()).append("\n");
                    continue;
                }

                //store suspect
                suspects.add(suspect);
                validRecords++;
            }
        }
        //reject db without valid records
        if (suspects.isEmpty()) {
            throw new IllegalArgumentException("No valid suspects found.");
        }
        return suspects;
    }

    //return db loading statistics
    public String getLoadSummary() {
        return "Total Records: " + totalRecords
                + "\nValid Records: " + validRecords
                + "\nInvalid Records: " + invalidRecords
                + "\nDuplicate IDs: " + duplicateRecords;
    }

    public String getErrorDetails() {
        return errorDetails.toString();
    }
}
