package ngrams;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;
import java.util.Collection;

/**
 * An object that provides utility methods for making queries on the
 * Google NGrams dataset (or a subset thereof).
 *
 * An NGramMap stores pertinent data from a "words file" and a "counts
 * file". It is not a map in the strict sense, but it does provide additional
 * functionality.
 *
 * @author Josh Hug
 */
public class NGramMap {

    final Map<String, TimeSeries> wordTimeSeriesMap;
    final TimeSeries totalWordCount;


    /**
     * Constructs an NGramMap from WORDSFILENAME and COUNTSFILENAME.
     */
    public NGramMap(String wordsFilename, String countsFilename) {
        wordTimeSeriesMap = new HashMap<>();
        totalWordCount = new TimeSeries();
        loadWordFile(wordsFilename);
        loadCountFile(countsFilename);
    }

    private void loadWordFile(String fileName) {
        try (Scanner scanner = new Scanner(new File(fileName))) {
            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().split("\t");
                if (parts.length < 3) {
                    continue;
                }

                String word = parts[0];
                int year = Integer.parseInt(parts[1]);
                double count = Double.parseDouble(parts[2]);

                wordTimeSeriesMap.computeIfAbsent(word, k -> new TimeSeries()).put(year, count);
            }
        } catch (IOException e) {
            throw new RuntimeException("File not found: " + fileName, e);
        }
    }

    private void loadCountFile(String fileName) {
        try (Scanner scanner = new Scanner(new File(fileName))) {
            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().split(",");
                if (parts.length < 2) {
                    continue;
                }

                int year = Integer.parseInt(parts[0]);
                double count = Double.parseDouble(parts[1]);

                totalWordCount.put(year, count);
            }
        } catch (IOException e) {
            throw new RuntimeException("File not found: " + fileName, e);
        }
    }

    /**
     * Provides the history of WORD between STARTYEAR and ENDYEAR, inclusive of both ends. The
     * returned TimeSeries should be a copy, not a link to this NGramMap's TimeSeries. In other
     * words, changes made to the object returned by this function should not also affect the
     * NGramMap. This is also known as a "defensive copy". If the word is not in the data files,
     * returns an empty TimeSeries.
     */
    public TimeSeries countHistory(String word, int startYear, int endYear) {
        TimeSeries ts = wordTimeSeriesMap.get(word);
        if (ts == null) {
            return new TimeSeries();
        }
        return new TimeSeries(ts, startYear, endYear);
    }

    /**
     * Provides the history of WORD. The returned TimeSeries should be a copy, not a link to this
     * NGramMap's TimeSeries. In other words, changes made to the object returned by this function
     * should not also affect the NGramMap. This is also known as a "defensive copy". If the word
     * is not in the data files, returns an empty TimeSeries.
     */
    public TimeSeries countHistory(String word) {
       return wordTimeSeriesMap.getOrDefault(word, new TimeSeries());
    }

    /**
     * Returns a defensive copy of the total number of words recorded per year in all volumes.
     */
    public TimeSeries totalCountHistory() {
        return new TimeSeries(totalWordCount);
    }

    /**
     * Provides a TimeSeries containing the relative frequency per year of WORD between STARTYEAR
     * and ENDYEAR, inclusive of both ends. If the word is not in the data files, returns an empty
     * TimeSeries.
     */
    public TimeSeries weightHistory(String word, int startYear, int endYear) {
        TimeSeries wordHistory = countHistory(word, startYear, endYear);
        TimeSeries totalHistory = new TimeSeries(totalWordCount, startYear, endYear);
        if (wordHistory.isEmpty() || totalHistory.isEmpty()) {
            return new TimeSeries();
        }

        return removeNullValues(wordHistory.dividedBy(totalHistory));
    }

    private TimeSeries removeNullValues(TimeSeries ts) {
        TimeSeries result = new TimeSeries();

        for (int year : ts.keySet()) {
            if (ts.get(year) != null) {
                result.put(year, ts.get(year));
            }
        }
        return result;
    }

    /**
     * Provides a TimeSeries containing the relative frequency per year of WORD compared to all
     * words recorded in that year. If the word is not in the data files, returns an empty
     * TimeSeries.
     */
    public TimeSeries weightHistory(String word) {
        TimeSeries wordHistory = countHistory(word);
        if (wordHistory.isEmpty() || totalWordCount.isEmpty()) {
            return new TimeSeries();
        }

        return removeNullValues(wordHistory.dividedBy(totalWordCount));
    }

    /**
     * Provides the summed relative frequency per year of all words in WORDS between STARTYEAR and
     * ENDYEAR, inclusive of both ends. If a word does not exist in this time frame, ignore it
     * rather than throwing an exception.
     */
    public TimeSeries summedWeightHistory(Collection<String> words, int startYear, int endYear) {
        TimeSeries result = new TimeSeries();
        for (String word : words) {
            result = result.plus(weightHistory(word, startYear, endYear));
        }
        return removeNullValues(result);
    }

    /**
     * Returns the summed relative frequency per year of all words in WORDS. If a word does not
     * exist in this time frame, ignore it rather than throwing an exception.
     */
    public TimeSeries summedWeightHistory(Collection<String> words) {
        TimeSeries result = new TimeSeries();
        for (String word : words) {
            result = result.plus(weightHistory(word));
        }
        return removeNullValues(result);
    }

}
