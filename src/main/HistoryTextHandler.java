package main;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;
import ngrams.NGramMap;
import ngrams.TimeSeries;

import java.util.List;

public class HistoryTextHandler extends NgordnetQueryHandler {
    NGramMap ngm;

    public HistoryTextHandler(NGramMap q) {
        this.ngm = q;
    }

    @Override
    public String handle(NgordnetQuery q) {
        List<String> words = q.words();
        int startYear = q.startYear();
        int endYear = q.endYear();
        StringBuilder sb = new StringBuilder();

        for (String word : words) {
            TimeSeries ts = ngm.weightHistory(word, startYear, endYear);
            sb.append(word).append(": ").append(ts.toString()).append("\n");
        }
        return sb.toString();
    }
}
