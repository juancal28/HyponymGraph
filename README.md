# NGordnet - Google NGrams Explorer

A web application for exploring word usage trends over time using the [Google NGrams](https://books.google.com/ngrams) dataset. Query word frequencies from published books and visualize how language evolves across centuries.

## Features

- **Word Frequency Charts** - Generate time-series plots showing how often words appear in published text across a given year range
- **Text-Based History** - View raw frequency data as text for precise numerical analysis
- **Weighted Frequencies** - Compare word usage relative to total published words per year
- **Multi-Word Queries** - Track and compare multiple words simultaneously on a single chart

## Tech Stack

- **Java** - Core language
- **Spark Framework** - Lightweight web server
- **XChart** - Chart generation library
- **Gson** - JSON serialization
- **JUnit 5** - Testing framework

## Project Structure

```
src/
  browser/      # Web server and request handling
  main/         # Entry point and request handlers
  ngrams/       # Core data structures (TimeSeries, NGramMap)
  plotting/     # Chart generation and encoding
  utils/        # File path constants
static/         # HTML/CSS/JS frontend
tests/          # Unit tests
data/ngrams/    # Word frequency CSV datasets (not included)
```

## Setup

### Prerequisites

- Java 8+
- Google NGrams data files placed in `./data/ngrams/`:
  - `top_49887_words.csv` - Word frequency data
  - `total_counts.csv` - Total word counts per year

### Running

1. Compile the project with all dependencies on the classpath.
2. Run `main.Main` to start the server.
3. Open `http://localhost:4567/ngordnet_2a.html` in your browser.
4. Enter one or more words (comma-separated), a start year, and an end year, then click **history** for a chart or **history (text)** for raw data.

## How It Works

`NGramMap` loads word frequency CSVs into `TimeSeries` objects (year-to-count mappings). When a user submits a query through the web UI, JavaScript sends an AJAX request to the Spark server, which routes it to the appropriate handler. `HistoryHandler` returns a Base64-encoded chart image; `HistoryTextHandler` returns the data as formatted text.
