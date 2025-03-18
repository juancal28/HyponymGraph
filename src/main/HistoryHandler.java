package main;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;
import ngrams.NGramMap;
import ngrams.TimeSeries;
import org.knowm.xchart.XYChart;
import plotting.Plotter;

import java.util.ArrayList;
import java.util.List;

public class HistoryHandler extends NgordnetQueryHandler {

    NGramMap ngm;

    public HistoryHandler(NGramMap q) {
        this.ngm = q;
    }

    @Override
    public String handle(NgordnetQuery q) {
        List<String> words = q.words();
        int startYear = q.startYear();
        int endYear = q.endYear();

        List<TimeSeries> tsList = new ArrayList<TimeSeries>();
        for (String word : words) {
            TimeSeries ts = ngm.weightHistory(word, startYear, endYear);
            tsList.add(ts);
        }

        XYChart chart = Plotter.generateTimeSeriesChart(words, tsList);
        return Plotter.encodeChartAsString(chart);
    }

}
