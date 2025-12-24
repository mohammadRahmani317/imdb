# IMDb Technical Assignment

## Project Overview

This project is a system for importing data from **IMDb** files into a database using **Spring Boot** to expose the
necessary APIs. The data includes information about **persons** (Person), **titles** (Movies/Shows), **ratings**, and
other related aspects. These data files are in **TSV** (Tab Separated Values) format with **GZIP** compression and need
to be imported into a database.

The project follows **BCE** (Boundary-Control-Entity) architecture for clean separation of concerns.

---

## Project Structure

The project is divided into several packages, each responsible for a different set of functionality:

```plaintext
com.lobox.imdb
├── importdata # Responsible for importing data from files
├── person # Contains models and logic related to persons
├── title # Contains models and logic for movie/show data, ratings, etc.
├── metrics # For counting and logging HTTP requests
```

## Packages and Responsibilities

### 1. **com.lobox.imdb.importdata**:

- **Responsibility**: This package handles the import of data from various TSV files into the database, including person
  data, title data, ratings, and crew information.
- **Classes**:
    - `ImportResource`: Manages the incoming API requests for data import.
    - `ImportServiceImpl`: The logic for importing the data.

### 2. **com.lobox.imdb.person**:

- **Responsibility**: Manages information about persons (actors, directors, etc.) in IMDb.
- **Classes**:
    - `PersonService`: Logic for importing and handling person data.
    - `PersonServiceImpl`: Implementation of the person data handling logic.

### 3. **com.lobox.imdb.title**:

- **Responsibility**: Manages information related to movies/shows (titles), including their ratings, crew (directors,
  writers), and actors.
- **Classes**:
    - `TitleService`: Logic for importing and managing movie/show data.
    - `TitleServiceImpl`: Implementation of the logic for managing titles, crew, and actors.

### 4. **com.lobox.imdb.metrics**:

- **Responsibility**: Tracks and logs the number of HTTP requests.
- **Classes**:
    - `MetricService`: Service for tracking the HTTP request count.
    - `HttpRequestCountingFilter`: A filter that tracks requests and logs them.

---

## Running the Project

### Prerequisites:

1. **Java 17+**
2. **Maven** for building and managing dependencies
3. **Spring Boot** for developing the APIs

### Steps to Run:

1. Extract the project files from the ZIP.
2. Install dependencies:
```bash
   mvn clean install
```

```bash
   mvn spring-boot:run
   ```

---

## Configuration:

The configuration options can be found in the `application.yml` file. It includes settings for the database, data paths,
and other necessary parameters.

- `imdb.data.path`: The local path where the data files (such as `name.basics.tsv.gz`, `title.basics.tsv.gz`, etc.) are
  stored.
- `import.max.records`: The maximum number of records that should be processed in one import cycle.

---

## Available APIs

1. **/api/import (POST)**
    - **Purpose**: This API imports data from various IMDb files into the database.
    - **Details**: When triggered, this API will process and import data from files such
      as `name.basics.tsv.gz`, `title.basics.tsv.gz`, and others into the database.

2. **/api/titles/director-writer-alive (GET)**
    - **Purpose**: Returns a list of titles where the director and writer are the same person and both are alive.
    - **Details**: This API returns movies or shows where the director and writer are the same and alive.

3. **/api/titles/by-actors (GET)**
    - **Parameters**:
        - `actor1`: Name of the first actor
        - `actor2`: Name of the second actor
    - **Purpose**: Returns a list of titles where both actors appear.

4. **/api/titles/best-by-genre (GET)**
    - **Parameters**:
        - `genre`: The genre of the movies/shows
    - **Purpose**: Returns the best movies/shows in the specified genre, sorted by year, average rating, and number of
      votes.

5. **/api/metrics/requests (GET)**
    - **Purpose**: Returns the total number of HTTP requests the server has processed.

---

## Data Import Process

Data is imported from GZIP-compressed TSV (Tab Separated Values) files. Each file corresponds to a specific data
category:

- `name.basics.tsv.gz`: Person data (Actors, Directors, etc.)
- `title.basics.tsv.gz`: Movie/Show data (Titles)
- `title.crew.tsv.gz`: Crew data (Directors, Writers)
- `title.principals.tsv.gz`: Actor data (Actors)
- `title.ratings.tsv.gz`: Ratings data (Movie/Show Ratings)

### How Data is Processed

- **importAll**: All data files are processed together.
- **Batch Processing**: Data is processed in batches to prevent overloading the system.
- **DTO Creation**: Each row of data is converted into a DTO (Data Transfer Object) before being saved into the
  database.

---

## Additional Notes

- If you need to change any configurations, you can modify the `application.yml` file.
- If you want to inspect the data or configurations, you can use the H2 console for database inspection.

---

## Summary

This project enables you to import IMDb data into a database and provides APIs for filtering and processing this data.
You can use the APIs to query for various movie/show details based on specific criteria, such as directors, writers,
actors, and genres.

